package com.folda.app.data.files

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.net.toUri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal class AndroidFileRepository(
    private val resolver: ContentResolver,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : FileRepository {
    override suspend fun readSelection(documentIds: List<String>): FileSelection =
        withContext(ioDispatcher) {
            val uniqueIds = documentIds.distinct()
            val files = uniqueIds.mapNotNull { id ->
                ensureActive()
                try {
                    readName(id.toUri())?.let { name -> SelectedFile(id, name) }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: RuntimeException) {
                    // A provider can reject one URI while the rest of the selection is readable.
                    null
                }
            }
            FileSelection(files, hasUnreadableFiles = files.size != uniqueIds.size)
        }

    private fun readName(uri: Uri): String? =
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (column >= 0 && cursor.moveToFirst()) cursor.getString(column) else null
        }
}
