package com.ktabimai.mobileapp

import org.junit.Assert.*
import org.junit.Test

class SearchModeTest {
    @Test fun rejectsBlankInput() {
        SearchMode.entries.forEach { assertFalse(it.accepts("  ")) }
    }

    @Test fun bookSearchRequiresThreeCharacters() {
        assertFalse(SearchMode.Book.accepts(" ئا "))
        assertTrue(SearchMode.Book.accepts("ئانا"))
    }

    @Test fun shortTermsUseModeSpecificLimits() {
        assertTrue(SearchMode.Dictionary.accepts("ئا"))
        assertTrue(SearchMode.Content.accepts("ئا"))
        assertFalse(SearchMode.Quran.accepts("ئ"))
        assertTrue(SearchMode.Quran.accepts("ئا"))
    }
}
