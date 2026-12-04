package com.maale.browser.engine.gecko

import android.app.Activity
import android.os.Bundle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

class GeckoViewTestActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}

@RunWith(AndroidJUnit4::class)
class GeckoViewRuntimeInstrumentedTest {
    @Test
    fun runtimeOpensSessionAttachesViewAndLoadsLocalHttpPage() {
        val server = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        val requestReceived = CountDownLatch(1)
        val responseBody = "<!doctype html><html><head><title>MAALE runtime test</title></head><body><h1>GeckoView ready</h1></body></html>"
        val serverThread = Thread {
            server.accept().use { socket ->
                socket.soTimeout = 10_000
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                reader.readLine()
                while (reader.readLine()?.isNotEmpty() == true) {
                    // Consume request headers before writing the response.
                }
                requestReceived.countDown()
                val bytes = responseBody.toByteArray(Charsets.UTF_8)
                val output = socket.getOutputStream()
                output.write(
                    ("HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/html; charset=utf-8\r\n" +
                        "Content-Length: ${bytes.size}\r\n" +
                        "Connection: close\r\n\r\n").toByteArray(Charsets.US_ASCII)
                )
                output.write(bytes)
                output.flush()
            }
        }.apply {
            name = "maale-geckoview-test-http-server"
            isDaemon = true
            start()
        }

        val pageStopped = CountDownLatch(1)
        val pageLoadedSuccessfully = AtomicBoolean(false)
        val activeSession = AtomicReference<GeckoViewBrowserSession?>()
        val scenario = ActivityScenario.launch(GeckoViewTestActivity::class.java)
        try {
            scenario.onActivity { activity ->
                val engine = GeckoViewBrowserEngine(activity.applicationContext)
                assertEquals("geckoview", engine.engineId)
                val session = runBlocking { engine.createSession() }
                activeSession.set(session)
                session.setPageLoadListener { success ->
                    pageLoadedSuccessfully.set(success)
                    pageStopped.countDown()
                }
                activity.setContentView(session.createView(activity))

                val rejected = runCatching {
                    runBlocking { session.loadUrl("file:///etc/passwd") }
                }.exceptionOrNull()
                assertTrue(
                    "Non-HTTP(S) schemes must be rejected",
                    rejected is IllegalArgumentException
                )

                runBlocking {
                    session.loadUrl("http://127.0.0.1:${server.localPort}/runtime-check")
                }
            }

            assertTrue("GeckoView did not complete the local page load", pageStopped.await(60, TimeUnit.SECONDS))
            assertTrue("The local HTTP server did not receive a request", requestReceived.await(5, TimeUnit.SECONDS))
            assertTrue("GeckoView reported an unsuccessful page load", pageLoadedSuccessfully.get())
        } finally {
            scenario.onActivity {
                activeSession.get()?.closeFromUi()
            }
            scenario.close()
            server.close()
            serverThread.join(2_000)
        }
    }
}
