package com.folda.app.ui.home

import com.folda.app.data.files.SelectedFile

internal data class HomeUiState(
    val query: String,
    val matchingFiles: List<SelectedFile>,
    val hasFiles: Boolean,
    val hasUnreadableFiles: Boolean,
    val isLoading: Boolean,
)