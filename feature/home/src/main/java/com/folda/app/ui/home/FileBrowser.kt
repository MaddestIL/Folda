package com.folda.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.folda.feature.home.R
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.ImeAction

@Composable
internal fun FileBrowser(
    state: HomeUiState,
    searching: Boolean,
    choose: () -> Unit,
    changeQuery: (String) -> Unit,
    openSearch: () -> Unit,
    closeSearch: () -> Unit,
    onClearCategory: () -> Unit,
) {
    val files = if (searching) state.matchingFiles else state.visibleFiles
    Column(
        Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        if (searching) {
            SearchField(state.query, changeQuery, closeSearch)
            Text(stringResource(R.string.search_scope), style = MaterialTheme.typography.titleMedium)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.tab_files), Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = openSearch) {
                    Icon(painterResource(R.drawable.ic_search), stringResource(R.string.search_action))
                }
                FilledTonalIconButton(onClick = choose, enabled = !state.isLoading) {
                    Icon(painterResource(R.drawable.ic_add), stringResource(R.string.choose_file))
                }
            }
            state.activeCategory?.let { category ->
                InputChip(
                    selected = true,
                    onClick = onClearCategory,
                    label = { Text(stringResource(category.labelRes)) },
                    trailingIcon = { Icon(painterResource(R.drawable.ic_close), stringResource(R.string.category_clear)) },
                )
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            if (state.isLoading || state.hasUnreadableFiles) item { SelectionStatus(state) }
            if (files.isEmpty() && !state.isLoading) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        if (state.hasFiles && searching) {
                            Text(stringResource(R.string.empty_search))
                        } else {
                            Text(stringResource(R.string.empty_files))
                            Button(onClick = choose) { Text(stringResource(R.string.choose_file)) }
                        }
                    }
                }
            }
            items(files, key = { it.id }) { FileRow(it) }
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit, close: () -> Unit) {
    val focus = remember { FocusRequester() }
    val searchLabel = stringResource(R.string.search_hint)
    TextField(
        value = query,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = searchLabel },
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        leadingIcon = {
            IconButton(onClick = close) {
                Icon(painterResource(R.drawable.ic_back), stringResource(R.string.search_close))
            }
        },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { onChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.search_clear))
                }
            }
        },
    )
    LaunchedEffect(focus) { focus.requestFocus() }
}

@Composable
internal fun SelectionStatus(state: HomeUiState) {
    Column(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        if (state.isLoading) {
            Text(stringResource(R.string.reading))
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if (state.hasUnreadableFiles) {
            Text(stringResource(R.string.selection_error), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
internal fun FileRow(file: com.folda.app.data.files.SelectedFile) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Icon(painterResource(FileCategoryRules.iconRes(file.name, file.mimeType)), null, Modifier.padding(10.dp))
            }
            Text(file.name, maxLines = 3, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
