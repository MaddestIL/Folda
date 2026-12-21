package com.folda.app.ui.home

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.folda.app.data.files.FileRepository
import com.folda.app.data.files.SelectedFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class HomeViewModel(
    private val repository: FileRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val namesById = Bundle(savedStateHandle.get<Bundle>(FILES_KEY) ?: Bundle())
    private val mutableUiState = MutableStateFlow(buildUiState(isLoading = false))
    val uiState = mutableUiState.asStateFlow()

    fun onQueryChanged(query: String) {
        savedStateHandle[QUERY_KEY] = query
        mutableUiState.value = buildUiState(isLoading = uiState.value.isLoading)
    }

    fun onDocumentsSelected(ids: List<String>) {
        if (ids.isEmpty() || uiState.value.isLoading) return
        savedStateHandle[ERROR_KEY] = false
        mutableUiState.value = buildUiState(isLoading = true)
        viewModelScope.launch {
            val result = repository.readSelection(ids)
            result.files.forEach { file -> namesById.putString(file.id, file.name) }
            savedStateHandle[FILES_KEY] = Bundle(namesById)
            savedStateHandle[ERROR_KEY] = result.hasUnreadableFiles
            mutableUiState.value = buildUiState(isLoading = false)
        }
    }

    private fun buildUiState(isLoading: Boolean): HomeUiState {
        val query = savedStateHandle.get<String>(QUERY_KEY).orEmpty()
        val matchingFiles = namesById.keySet()
            .mapNotNull { id -> namesById.getString(id)?.let { name -> SelectedFile(id, name) } }
            .filter { it.name.contains(query.trim(), ignoreCase = true) }
            .sortedBy { it.name.lowercase() }
        return HomeUiState(
            query = query,
            matchingFiles = matchingFiles,
            hasFiles = !namesById.isEmpty,
            hasUnreadableFiles = savedStateHandle[ERROR_KEY] ?: false,
            isLoading = isLoading,
        )
    }

    private companion object {
        const val QUERY_KEY = "home_query"
        const val FILES_KEY = "home_selected_files"
        const val ERROR_KEY = "home_selection_error"
    }
}
