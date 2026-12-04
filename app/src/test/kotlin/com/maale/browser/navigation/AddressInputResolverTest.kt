package com.maale.browser.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AddressInputResolverTest {
    @Test
    fun blankInputDoesNothing() {
        assertNull(AddressInputResolver.resolve("  \n "))
    }

    @Test
    fun trimsAndAddsHttpsToDomain() {
        assertEquals(
            AddressInput.Navigate("https://example.com"),
            AddressInputResolver.resolve("  example.com  ")
        )
    }

    @Test
    fun preservesExplicitHttpSchemeAndPath() {
        assertEquals(
            AddressInput.Navigate("http://example.com/a?q=1"),
            AddressInputResolver.resolve("http://example.com/a?q=1")
        )
    }

    @Test
    fun preservesExplicitHttpsScheme() {
        assertEquals(
            AddressInput.Navigate("https://example.com"),
            AddressInputResolver.resolve("https://example.com")
        )
    }

    @Test
    fun treatsNaturalLanguageAsSearch() {
        assertEquals(
            AddressInput.Search("Maale culture and history"),
            AddressInputResolver.resolve(" Maale culture and history ")
        )
    }

    @Test
    fun treatsMalformedAndNonWebSchemesAsSearch() {
        assertEquals(
            AddressInput.Search("javascript:alert(1)"),
            AddressInputResolver.resolve("javascript:alert(1)")
        )
        assertEquals(
            AddressInput.Search("https://"),
            AddressInputResolver.resolve("https://")
        )
    }

    @Test
    fun rejectsCredentialBearingUrlsAsSearchInput() {
        assertEquals(
            AddressInput.Search("https://user:pass@example.com"),
            AddressInputResolver.resolve("https://user:pass@example.com")
        )
    }

    @Test
    fun acceptsLocalhostForDevelopment() {
        assertEquals(
            AddressInput.Navigate("https://localhost:8443"),
            AddressInputResolver.resolve("localhost:8443")
        )
    }
}
