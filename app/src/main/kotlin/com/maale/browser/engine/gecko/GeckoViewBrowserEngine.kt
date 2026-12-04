package com.maale.browser.engine.gecko

import android.content.Context
import android.os.Looper
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import com.maale.browser.engine.BrowserEngine
import com.maale.browser.engine.BrowserSession

/**
 * First GeckoView adapter. Runtime ownership is process-scoped because
 * GeckoView permits only one active runtime in an application process.
 */
class GeckoViewBrowserEngine(context: Context) : BrowserEngine {
    private val applicationContext = context.applicationContext

    override val engineId: String = ENGINE_ID

    override suspend fun createSession(): GeckoViewBrowserSession {
        requireMainThread()
        val geckoSession = GeckoSession()
        geckoSession.setContentDelegate(object : GeckoSession.ContentDelegate {})
        val browserSession = GeckoViewBrowserSession(geckoSession)
        geckoSession.open(GeckoRuntimeOwner.get(applicationContext))
        return browserSession
    }

    private companion object {
        const val ENGINE_ID = "geckoview"
    }
}

class GeckoViewBrowserSession internal constructor(
    private val geckoSession: GeckoSession
) : BrowserSession {
    @Volatile
    private var backAvailable = false

    @Volatile
    private var forwardAvailable = false

    private var attachedView: GeckoView? = null
    private var navigationStateListener: ((Boolean, Boolean) -> Unit)? = null
    private var pageLoadListener: ((Boolean) -> Unit)? = null

    init {
        geckoSession.setNavigationDelegate(object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                backAvailable = canGoBack
                navigationStateListener?.invoke(backAvailable, forwardAvailable)
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                forwardAvailable = canGoForward
                navigationStateListener?.invoke(backAvailable, forwardAvailable)
            }
        })
        geckoSession.setProgressDelegate(object : GeckoSession.ProgressDelegate {
            override fun onPageStop(session: GeckoSession, success: Boolean) {
                pageLoadListener?.invoke(success)
            }
        })
    }

    fun createView(context: Context): GeckoView {
        requireMainThread()
        check(attachedView == null) { "This browser session is already attached to a view." }
        return GeckoView(context).also { view ->
            view.setSession(geckoSession)
            attachedView = view
        }
    }

    fun setNavigationStateListener(listener: ((canGoBack: Boolean, canGoForward: Boolean) -> Unit)?) {
        requireMainThread()
        navigationStateListener = listener
        listener?.invoke(backAvailable, forwardAvailable)
    }

    /** Receives the success state after GeckoView finishes a page load. */
    fun setPageLoadListener(listener: ((success: Boolean) -> Unit)?) {
        requireMainThread()
        pageLoadListener = listener
    }

    fun releaseView() {
        requireMainThread()
        attachedView?.releaseSession()
        attachedView = null
    }

    /**
     * Synchronous UI-disposal hook. The BrowserSession contract remains
     * suspendable, while GeckoSession.close() itself is a main-thread API.
     */
    fun closeFromUi() {
        requireMainThread()
        releaseView()
        if (geckoSession.isOpen) {
            geckoSession.close()
        }
    }

    override suspend fun loadUrl(url: String) {
        require(url.startsWith("https://", ignoreCase = true) ||
            url.startsWith("http://", ignoreCase = true)) {
            "Only explicit HTTP(S) URLs may be loaded by the browser adapter."
        }
        geckoSession.loadUri(url)
    }

    override suspend fun goBack(): Boolean {
        if (!backAvailable) return false
        geckoSession.goBack()
        return true
    }

    override suspend fun goForward(): Boolean {
        if (!forwardAvailable) return false
        geckoSession.goForward()
        return true
    }

    override suspend fun reload() {
        geckoSession.reload()
    }

    override suspend fun stop() {
        geckoSession.stop()
    }

    override suspend fun close() {
        closeFromUi()
    }
}

private object GeckoRuntimeOwner {
    @Volatile
    private var runtime: GeckoRuntime? = null

    fun get(context: Context): GeckoRuntime {
        requireMainThread()
        return runtime ?: synchronized(this) {
            runtime ?: GeckoRuntime.create(context.applicationContext).also {
                runtime = it
            }
        }
    }
}

private fun requireMainThread() {
    check(Looper.myLooper() == Looper.getMainLooper()) {
        "GeckoView runtime and view lifecycle operations must run on the Android main thread."
    }
}
