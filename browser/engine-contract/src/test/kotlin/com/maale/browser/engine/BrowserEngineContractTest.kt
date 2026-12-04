package com.maale.browser.engine

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Executable consumer-side contract tests. Adapters can reuse this scenario
 * when they are introduced; this suite deliberately has no engine dependency.
 */
class BrowserEngineContractTest {
    @Test
    fun engineCreatesIndependentSessions() = runBlocking {
        val engine = RecordingEngine()
        val first = engine.createSession()
        val second = engine.createSession()

        assertEquals("test-engine", engine.engineId)
        assertTrue(first !== second)
        assertEquals(2, engine.createdSessions)
    }

    @Test
    fun sessionExposesNavigationAndLifecycleOperations() = runBlocking {
        val session = RecordingSession()

        session.loadUrl("https://example.com")
        assertTrue(session.goBack())
        assertTrue(session.goForward())
        session.reload()
        session.stop()
        session.close()

        assertEquals(
            listOf("load:https://example.com", "back", "forward", "reload", "stop", "close"),
            session.operations
        )
    }

    @Test
    fun navigationAvailabilityCanBeReportedAsUnavailable() = runBlocking {
        val session = RecordingSession(backAvailable = false, forwardAvailable = false)

        assertFalse(session.goBack())
        assertFalse(session.goForward())
    }

    private class RecordingEngine : BrowserEngine {
        override val engineId: String = "test-engine"
        var createdSessions: Int = 0
            private set

        override suspend fun createSession(): BrowserSession {
            createdSessions += 1
            return RecordingSession()
        }
    }

    private class RecordingSession(
        private val backAvailable: Boolean = true,
        private val forwardAvailable: Boolean = true
    ) : BrowserSession {
        val operations = mutableListOf<String>()

        override suspend fun loadUrl(url: String) {
            operations += "load:$url"
        }

        override suspend fun goBack(): Boolean {
            operations += "back"
            return backAvailable
        }

        override suspend fun goForward(): Boolean {
            operations += "forward"
            return forwardAvailable
        }

        override suspend fun reload() {
            operations += "reload"
        }

        override suspend fun stop() {
            operations += "stop"
        }

        override suspend fun close() {
            operations += "close"
        }
    }
}
