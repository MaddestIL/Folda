package com.folda.app.data.files

internal data class SelectedFile(val id: String, val name: String)

internal data class FileSelection(
    val files: List<SelectedFile>,
    val hasUnreadableFiles: Boolean,
)

internal interface FileRepository {
    suspend fun readSelection(documentIds: List<String>): FileSelection
}
