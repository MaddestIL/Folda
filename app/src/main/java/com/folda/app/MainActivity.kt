package com.folda.app

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoldaTheme { FoldaHome() }
        }
    }
}

@Composable
private fun FoldaTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        dark -> darkColorScheme(primary = Color(0xFF97E6C1), primaryContainer = Color(0xFF214C3C))
        else -> lightColorScheme(primary = Color(0xFF12694E), primaryContainer = Color(0xFFC0F1D9))
    }

    MaterialTheme(colorScheme = colors, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoldaHome() {
    val context = LocalContext.current
    var namesByUri by rememberSaveable { mutableStateOf(Bundle()) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectionFailed by rememberSaveable { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            val updated = Bundle(namesByUri)
            selectionFailed = false
            for (uri in uris) {
                val name = runCatching { readName(context.contentResolver, uri) }.getOrNull()
                if (name == null) {
                    selectionFailed = true
                } else {
                    updated.putString(uri.toString(), name)
                }
            }
            namesByUri = updated
        }
    }

    val matchingFiles = namesByUri.keySet()
        .mapNotNull { key -> namesByUri.getString(key)?.let { key to it } }
        .filter { (_, name) -> name.contains(query.trim(), ignoreCase = true) }
        .sortedBy { (_, name) -> name.lowercase() }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(onClick = { picker.launch(arrayOf("*/*")) }) {
                            Text(stringResource(R.string.choose_file))
                        }
                        Image(
                            painter = painterResource(R.drawable.ic_folda),
                            contentDescription = null,
                            modifier = Modifier.size(72.dp),
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(!namesByUri.isEmpty) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        label = { Text(stringResource(R.string.search_hint)) },
                    )
                }
            }

            if (selectionFailed) {
                item {
                    Text(
                        stringResource(R.string.selection_error),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            if (matchingFiles.isEmpty()) {
                item {
                    val message = if (namesByUri.isEmpty) R.string.empty_files else R.string.empty_search
                    Text(stringResource(message), modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            items(matchingFiles, key = { (uri, _) -> uri }) { (_, name) ->
                Column {
                    ListItem(headlineContent = { Text(name) })
                    HorizontalDivider()
                }
            }
        }
    }
}

private fun readName(resolver: android.content.ContentResolver, uri: Uri): String? =
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (column >= 0 && cursor.moveToFirst()) cursor.getString(column) else null
    }
