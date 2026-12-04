package com.maale.browser.engine

/**
 * Engine-neutral contract. Browser features depend on this API rather than
 * directly on GeckoView classes.
 */
interface BrowserEngine {
    val engineId: String

    suspend fun createSession(): BrowserSession
}

interface BrowserSession {
    suspend fun loadUrl(url: String)

    suspend fun goBack(): Boolean

    suspend fun goForward(): Boolean

    suspend fun reload()

    suspend fun stop()

    suspend fun close()
}
