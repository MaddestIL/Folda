package com.folda.app.ui.home

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import com.folda.feature.home.R
import com.folda.app.data.files.FileRepository
import com.folda.app.data.files.SelectedFile
import com.folda.app.data.files.StorageStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val repository: FileRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val names = Bundle(savedStateHandle.get<Bundle>(FILES_KEY) ?: Bundle())
    private val types = Bundle(savedStateHandle.get<Bundle>(MIME_KEY) ?: Bundle())
    private var order: List<String> = savedStateHandle.get<ArrayList<String>>(ORDER_KEY).orEmpty()
    private val pendingSelections = ArrayDeque<List<String>>()
    private var storage: StorageStats? = null
    private var storageLoading = true
    private var isLoading = names.size() > 0
    private val mutableUiState = MutableStateFlow(buildUiState())
    val uiState = mutableUiState.asStateFlow()

    init {
        viewModelScope.launch {
            storage = repository.storageStats()?.takeIf { it.totalBytes > 0 }
            storageLoading = false
            publish()
        }
        if (isLoading) readFiles(names.keySet().toList(), restoring = true)
    }

    fun onQueryChanged(query: String) {
        savedStateHandle[QUERY_KEY] = query
        val current = uiState.value
        mutableUiState.value = current.copy(
            query = query,
            matchingFiles = current.selectedFiles.filter { FileCategoryRules.matchesQuery(it.name, query) },
        )
    }

    fun onTabSelected(tab: HomeTab) {
        savedStateHandle[TAB_KEY] = tab.name
        savedStateHandle[SEARCH_KEY] = false
        savedStateHandle.remove<String>(CATEGORY_KEY)
        publish()
    }

    fun onCategorySelected(extension: String?) {
        savedStateHandle[CATEGORY_KEY] = extension
        savedStateHandle[TAB_KEY] = HomeTab.Files.name
        savedStateHandle[SEARCH_KEY] = false
        publish()
    }

    fun onSearchOpened() {
        savedStateHandle[SEARCH_KEY] = true
        publish()
    }

    fun onSearchClosed() {
        savedStateHandle[SEARCH_KEY] = false
        publish()
    }

    fun onDocumentsSelected(ids: List<String>) {
        if (ids.isEmpty()) return
        val selection = ids.distinct()
        if (isLoading) {
            pendingSelections.addLast(selection)
            return
        }
        savedStateHandle[ERROR_KEY] = false
        isLoading = true
        publish()
        readFiles(selection, restoring = false)
    }

    private fun readFiles(ids: List<String>, restoring: Boolean) {
        viewModelScope.launch {
            try {
                val result = repository.readSelection(ids)
                result.files.forEach { file ->
                    names.putString(file.id, file.name)
                    types.putString(file.id, file.mimeType)
                }
                savedStateHandle[FILES_KEY] = Bundle(names)
                savedStateHandle[MIME_KEY] = Bundle(types)
                if (!restoring) {
                    order = SelectionOrder.newestFirst(order, result.files.map { it.id })
                    savedStateHandle[ORDER_KEY] = ArrayList(order)
                }
                if (result.hasUnreadableFiles) savedStateHandle[ERROR_KEY] = true
            } finally {
                val coroutineActive = currentCoroutineContext().isActive
                if (coroutineActive && pendingSelections.isNotEmpty()) {
                    val nextSelection = pendingSelections.removeFirst()
                    isLoading = true
                    publish()
                    readFiles(nextSelection, restoring = false)
                } else {
                    isLoading = false
                    publish()
                }
            }
        }
    }

    private fun publish() {
        mutableUiState.value = buildUiState()
    }

    private fun buildUiState(): HomeUiState {
        val all = names.keySet().mapNotNull { id ->
            names.getString(id)?.let { SelectedFile(id, it, types.getString(id)) }
        }.sortedBy { it.name.lowercase() }
        val byId = all.associateBy { it.id }
        val history = order.mapNotNull(byId::get)
        val query = savedStateHandle.get<String>(QUERY_KEY).orEmpty()
        val groups = all.groupBy { FileCategoryRules.category(it.name, it.mimeType) }
        fun category(key: String, icon: Int, label: Int) =
            FileCategory(key, icon, label, groups[key].orEmpty().size)

        val categories = listOf(
            category("images", R.drawable.ic_image, R.string.category_images),
            category("documents", R.drawable.ic_document, R.string.category_documents),
            category("archive", R.drawable.ic_archive, R.string.category_archives),
            category("other", R.drawable.ic_files, R.string.category_other),
        ).filter { it.count > 0 }
        val categoryKey = savedStateHandle.get<String>(CATEGORY_KEY)
        val active = categories.firstOrNull { it.extension == categoryKey }
        val tab = savedStateHandle.get<String>(TAB_KEY)
        return HomeUiState(
            selectedFiles = all,
            visibleFiles = (active?.let { groups[it.extension] } ?: all).orEmpty().sortedBy { it.name.lowercase() },
            recentFiles = history.take(4),
            lastArchive = history.firstOrNull { FileCategoryRules.matches(it.name, "archive", it.mimeType) },
            categories = categories,
            activeCategory = active,
            query = query,
            matchingFiles = all.filter { FileCategoryRules.matchesQuery(it.name, query) },
            tab = HomeTab.entries.firstOrNull { it.name == tab } ?: HomeTab.Home,
            searching = savedStateHandle[SEARCH_KEY] ?: false,
            storage = storage,
            storageFailed = !storageLoading && storage == null,
            storageLoading = storageLoading,
            hasFiles = all.isNotEmpty(),
            hasUnreadableFiles = savedStateHandle[ERROR_KEY] ?: false,
            isLoading = isLoading,
        )
    }

    private companion object {
        const val QUERY_KEY = "home_query"
        const val FILES_KEY = "home_selected_files"
        const val MIME_KEY = "home_mime_types"
        const val ORDER_KEY = "home_selection_order"
        const val ERROR_KEY = "home_selection_error"
        const val TAB_KEY = "home_tab"
        const val SEARCH_KEY = "home_searching"
        const val CATEGORY_KEY = "home_category"
    }
}
