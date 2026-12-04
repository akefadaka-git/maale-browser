package com.maale.browser

/**
 * Classifies text entered in the browser address field without performing
 * network access or relying on an Android runtime.
 */
sealed interface AddressInput {
    data object Empty : AddressInput
    data class Navigate(val url: String) : AddressInput
    data class Search(val query: String) : AddressInput
}

object AddressInputResolver {
    fun resolve(rawInput: String): AddressInput {
        val input = rawInput.trim()
        if (input.isEmpty()) return AddressInput.Empty

        if (input.startsWith("https://", ignoreCase = true) ||
            input.startsWith("http://", ignoreCase = true)
        ) {
            return if (hasValidWebAuthority(input)) {
                AddressInput.Navigate(input)
            } else {
                AddressInput.Search(input)
            }
        }

        val looksLikeHost = !input.any(Char::isWhitespace) &&
            input.contains('.') &&
            !input.startsWith('.') &&
            !input.endsWith('.')

        return if (looksLikeHost && hasValidWebAuthority("https://$input")) {
            AddressInput.Navigate("https://$input")
        } else {
            AddressInput.Search(input)
        }
    }

    private fun hasValidWebAuthority(value: String): Boolean {
        val authority = value.substringAfter("://", missingDelimiterValue = "")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
        return authority.isNotBlank() && authority.contains('.') &&
            !authority.startsWith('.') && !authority.endsWith('.')
    }
}
