package com.maale.browser.navigation

import java.net.URI

/**
 * Resolves the address-field input without coupling navigation policy to Compose
 * or to a particular browser engine.
 */
sealed interface AddressInput {
    data class Navigate(val url: String) : AddressInput
    data class Search(val query: String) : AddressInput
}

object AddressInputResolver {
    fun resolve(rawInput: String): AddressInput? {
        val input = rawInput.trim()
        if (input.isEmpty()) return null

        val candidate = if (hasWebScheme(input)) input else "https://$input"
        val uri = runCatching { URI(candidate) }.getOrNull()
        val host = uri?.host

        return if (
            uri != null &&
            uri.scheme in setOf("http", "https") &&
            !host.isNullOrBlank() &&
            (host.contains('.') || host.equals("localhost", ignoreCase = true)) &&
            uri.rawUserInfo == null
        ) {
            AddressInput.Navigate(uri.toASCIIString())
        } else {
            AddressInput.Search(input)
        }
    }

    private fun hasWebScheme(input: String): Boolean =
        input.startsWith("http://", ignoreCase = true) ||
            input.startsWith("https://", ignoreCase = true)
}
