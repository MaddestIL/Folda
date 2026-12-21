package com.folda.app.data.files

import android.content.ContentResolver
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import androidx.core.net.toUri
import com.folda.app.di.IoDispatcher
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal class AndroidFileRepository @Inject constructor(
    private val resolver: ContentResolver,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : FileRepository {
    override suspend fun readSelection(documentIds: List<String>): FileSelection =
        withContext(ioDispatcher) {
            val uniqueIds = documentIds.distinct()
            val files = uniqueIds.mapNotNull { id ->
                ensureActive()
                readFile(id.toUri())
            }
            FileSelection(files, hasUnreadableFiles = files.size != uniqueIds.size)
        }

    override suspend fun storageStats(): StorageStats? = withContext(ioDispatcher) {
        val statFs = try {
            StatFs(Environment.getDataDirectory().path)
        } catch (_: IllegalArgumentException) {
            return@withContext null
        }
        StorageStats(statFs.totalBytes - statFs.availableBytes, statFs.availableBytes, statFs.totalBytes)
    }

    private fun readFile(uri: Uri): SelectedFile? {
        val name = readProviderOrNull {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (column >= 0 && cursor.moveToFirst()) cursor.getString(column) else null
            }
        } ?: return null
        val mimeType = readProviderOrNull { resolver.getType(uri) }
        return SelectedFile(uri.toString(), name, mimeType)
    }
}

internal inline fun <T> readProviderOrNull(read: () -> T): T? = try {
    read()
} catch (e: CancellationException) {
    throw e
} catch (_: RuntimeException) {
    null
}
