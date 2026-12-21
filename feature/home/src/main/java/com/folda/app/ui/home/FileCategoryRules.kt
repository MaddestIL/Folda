package com.folda.app.ui.home

internal object FileCategoryRules {
    private val types = mapOf(
        "images" to setOf("jpg", "jpeg", "png", "gif", "webp", "heic"),
        "documents" to setOf("pdf", "doc", "docx", "txt", "rtf", "xls", "xlsx", "ppt", "pptx"),
        "archive" to setOf("zip", "rar", "7z", "tar", "gz"),
    )

    fun category(name: String, mimeType: String? = null): String {
        when {
            mimeType?.startsWith("image/") == true -> return "images"
            mimeType in setOf(
                "application/zip", "application/vnd.rar", "application/x-tar",
                "application/gzip", "application/x-gzip",
            ) || mimeType?.contains("compressed") == true || mimeType?.contains("archive") == true -> return "archive"
            mimeType?.startsWith("text/") == true || mimeType?.startsWith("application/pdf") == true || mimeType?.contains("document") == true -> return "documents"
        }
        val extension = name.substringAfterLast('.', "").lowercase()
        return types.entries.firstOrNull { extension in it.value }?.key ?: "other"
    }

    fun matches(name: String, category: String, mimeType: String? = null): Boolean = category(name, mimeType) == category
    fun matchesQuery(name: String, query: String): Boolean = name.contains(query.trim(), ignoreCase = true)
    fun iconRes(name: String, mimeType: String?): Int = when (category(name, mimeType)) {
        "images" -> com.folda.feature.home.R.drawable.ic_image
        "archive" -> com.folda.feature.home.R.drawable.ic_archive
        "documents" -> com.folda.feature.home.R.drawable.ic_document
        else -> com.folda.feature.home.R.drawable.ic_files
    }
}
