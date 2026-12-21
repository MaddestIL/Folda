package com.folda.app.data.files

data class SelectedFile(val id: String, val name: String, val mimeType: String? = null)

data class FileSelection(
    val files: List<SelectedFile>,
    val hasUnreadableFiles: Boolean,
)

data class StorageStats(val usedBytes: Long, val availableBytes: Long, val totalBytes: Long)

interface FileRepository {
    suspend fun readSelection(documentIds: List<String>): FileSelection
    suspend fun storageStats(): StorageStats?
}
