package com.folda.app.data.files

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadProviderOrNullTest {
    @Test
    fun returnsNullWhenProviderFails() {
        assertNull(readProviderOrNull<String> { throw IllegalStateException("provider failed") })
    }

    @Test(expected = CancellationException::class)
    fun propagatesCancellation() {
        readProviderOrNull { throw CancellationException("cancelled") }
    }

    @Test
    fun returnsProviderValue() {
        assertEquals("document.txt", readProviderOrNull { "document.txt" })
    }
}
