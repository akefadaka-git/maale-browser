package com.maale.browser

import org.junit.Assert.assertEquals
import org.junit.Test

class AddressInputResolverTest {
    @Test
    fun blankInputIsEmpty() {
        assertEquals(AddressInput.Empty, AddressInputResolver.resolve("  \n "))
    }

    @Test
    fun trimsAndAddsHttpsToHost() {
        assertEquals(
            AddressInput.Navigate("https://example.com"),
            AddressInputResolver.resolve("  example.com  ")
        )
    }

    @Test
    fun preservesExplicitHttpsUrl() {
        val url = "https://example.com/path?q=maale"
        assertEquals(AddressInput.Navigate(url), AddressInputResolver.resolve(url))
    }

    @Test
    fun preservesExplicitHttpUrl() {
        val url = "http://example.com"
        assertEquals(AddressInput.Navigate(url), AddressInputResolver.resolve(url))
    }

    @Test
    fun plainWordsBecomeSearchQueries() {
        assertEquals(
            AddressInput.Search("Maale Browser"),
            AddressInputResolver.resolve(" Maale Browser ")
        )
    }

    @Test
    fun malformedExplicitUrlFallsBackToSearch() {
        assertEquals(
            AddressInput.Search("https://"),
            AddressInputResolver.resolve("https://")
        )
    }

    @Test
    fun singleLabelAndDottedEdgeCasesAreSearchQueries() {
        assertEquals(AddressInput.Search("localhost"), AddressInputResolver.resolve("localhost"))
        assertEquals(AddressInput.Search(".example.com"), AddressInputResolver.resolve(".example.com"))
        assertEquals(AddressInput.Search("example.com."), AddressInputResolver.resolve("example.com."))
    }
}
