package com.folda.app.ui.home

import android.text.format.Formatter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.folda.feature.home.R
@Composable
internal fun Dashboard(
    appName: String,
    state: HomeUiState,
    choose: () -> Unit,
    search: () -> Unit,
    showCategory: (String) -> Unit,
    onShowFiles: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Text(appName, style = MaterialTheme.typography.displaySmall) }
        item {
            val label = stringResource(R.string.search_action)
            Surface(
                onClick = search,
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = label
                    role = Role.Button
                },
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = CircleShape,
            ) {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(R.drawable.ic_search), null)
                    Text(
                        state.query.ifBlank { stringResource(R.string.search_hint) },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        item { SelectionBanner(state.isLoading, choose) }
        if (state.isLoading || state.hasUnreadableFiles) item { SelectionStatus(state) }
        item { StorageCard(state) }
        if (state.categories.isNotEmpty()) {
            item {
                Text(stringResource(R.string.categories), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.categories.forEach { category ->
                        ElevatedAssistChip(
                            onClick = { showCategory(category.extension) },
                            label = {
                                Text(stringResource(R.string.category_count, stringResource(category.labelRes), category.count))
                            },
                            leadingIcon = { Icon(painterResource(category.iconRes), null, Modifier.size(18.dp)) },
                        )
                    }
                }
            }
        }
        state.lastArchive?.let { archive ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                ) {
                    Row(
                        Modifier.padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(painterResource(R.drawable.ic_archive), null, Modifier.size(32.dp))
                        Column {
                            Text(stringResource(R.string.last_archive), style = MaterialTheme.typography.labelLarge)
                            Text(archive.name, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                                overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        if (state.recentFiles.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.recent_title), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onShowFiles) { Text(stringResource(R.string.show_all)) }
                }
            }
            items(state.recentFiles.take(4), key = { it.id }) { FileRow(it) }
        }
    }
}

@Composable
private fun SelectionBanner(loading: Boolean, choose: () -> Unit) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(20.dp)) {
            val availableWidth = maxWidth
            val compact = availableWidth < 280.dp || LocalDensity.current.fontScale > 1.2f
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(stringResource(R.string.hero_title), style = MaterialTheme.typography.headlineSmall)
                    Button(onClick = choose, enabled = !loading, contentPadding = PaddingValues(18.dp, 12.dp)) {
                        Text(stringResource(R.string.choose_file))
                    }
                }
                if (!compact) {
                    Image(painterResource(R.drawable.folda_hero), null, Modifier.width(availableWidth * 0.46f))
                }
            }
        }
    }
}

@Composable
private fun StorageCard(state: HomeUiState) {
    val storage = state.storage
    if (storage == null) {
        if (state.storageLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (state.storageFailed) Text(stringResource(R.string.storage_error), color = MaterialTheme.colorScheme.error)
        return
    }
    val context = LocalContext.current
    val progress = animateFloatAsState(
        storage.usedBytes.toFloat() / storage.totalBytes, label = "Storage usage",
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(R.drawable.ic_storage), null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.storage_title), style = MaterialTheme.typography.titleMedium)
            }
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            Text(
                stringResource(
                    R.string.storage_values,
                    Formatter.formatShortFileSize(context, storage.usedBytes),
                    Formatter.formatShortFileSize(context, storage.availableBytes),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
