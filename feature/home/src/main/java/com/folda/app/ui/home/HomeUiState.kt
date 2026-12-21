package com.folda.app.ui.home

import com.folda.app.data.files.SelectedFile
import com.folda.app.data.files.StorageStats
import androidx.annotation.DrawableRes

internal data class HomeUiState(
    val selectedFiles: List<SelectedFile>,
    val visibleFiles: List<SelectedFile>,
    val recentFiles: List<SelectedFile>,
    val lastArchive: SelectedFile?,
    val categories: List<FileCategory>,
    val activeCategory: FileCategory?,
    val query: String,
    val matchingFiles: List<SelectedFile>,
    val tab: HomeTab,
    val searching: Boolean,
    val storage: StorageStats?,
    val storageFailed: Boolean,
    val storageLoading: Boolean,
    val hasFiles: Boolean,
    val hasUnreadableFiles: Boolean,
    val isLoading: Boolean,
)

internal data class FileCategory(val extension: String, @param:DrawableRes val iconRes: Int, val labelRes: Int, val count: Int)

internal enum class HomeTab { Home, Files, Favorites }
