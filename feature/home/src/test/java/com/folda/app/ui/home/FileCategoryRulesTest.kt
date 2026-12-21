package com.folda.app.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileCategoryRulesTest {
    @Test fun recognizesAvailableCategoriesCaseInsensitively() {
        assertEquals("archive", FileCategoryRules.category("backup.ZIP"))
        assertEquals("images", FileCategoryRules.category("photo.jpeg"))
        assertEquals("documents", FileCategoryRules.category("notes.PDF"))
        assertEquals("other", FileCategoryRules.category("data.bin"))
        assertEquals("other", FileCategoryRules.category("README"))
    }

    @Test fun duplicateSelectionMovesSuccessfullyReadFileToTopOnce() {
        assertEquals(listOf("b", "a", "c"), SelectionOrder.newestFirst(listOf("a", "b", "c"), listOf("b", "b")))
    }

    @Test fun partialReadKeepsOldFilesAndPromotesSuccessfulFile() {
        assertEquals(listOf("b", "a", "c"), SelectionOrder.newestFirst(listOf("a", "b", "c"), listOf("b")))
    }

    @Test fun cancellationOrTotalReadFailurePreservesExistingOrder() {
        assertEquals(listOf("a", "b"), SelectionOrder.newestFirst(listOf("a", "b"), emptyList()))
    }

    @Test fun prefersProviderMimeAndFallsBackToExtension() {
        assertEquals("images", FileCategoryRules.category("Photo", "image/avif"))
        assertEquals("archive", FileCategoryRules.category("backup", "application/x-compressed"))
        assertEquals("archive", FileCategoryRules.category("backup.ZIP", null))
    }

    @Test fun filtersByCategoryAndSearchQuery() {
        assertTrue(FileCategoryRules.matches("backup.zip", "archive"))
        assertFalse(FileCategoryRules.matches("backup.zip", "images"))
        assertTrue(FileCategoryRules.matchesQuery("Quarterly Report.PDF", " report "))
        assertFalse(FileCategoryRules.matchesQuery("Quarterly Report.PDF", "missing"))
    }
}
