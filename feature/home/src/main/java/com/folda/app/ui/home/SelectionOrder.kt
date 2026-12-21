package com.folda.app.ui.home

internal object SelectionOrder {
    fun newestFirst(existing: List<String>, successfullyRead: List<String>): List<String> {
        val selected = successfullyRead.distinct()
        return selected + existing.filterNot { it in selected }
    }
}
