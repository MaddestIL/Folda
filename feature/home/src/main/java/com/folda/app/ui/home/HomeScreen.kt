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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun HomeRoute(appName: String) {
    val viewModel: HomeViewModel = hiltViewModel()

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        viewModel.onDocumentsSelected(uris.map { it.toString() })
    }
    val choose = { picker.launch(arrayOf("*/*")) }
    BackHandler(enabled = state.searching || state.activeCategory != null) {
        if (state.searching) viewModel.onSearchClosed() else viewModel.onCategorySelected(null)
    }
    Scaffold(
        bottomBar = {
            NavigationBar {
                HomeTab.entries.forEach { tab ->
                    val (icon, label) = when (tab) {
                        HomeTab.Home -> R.drawable.ic_home to R.string.tab_home
                        HomeTab.Files -> R.drawable.ic_files to R.string.tab_files
                        HomeTab.Favorites -> R.drawable.ic_favorite to R.string.tab_favorites
                    }
                    NavigationBarItem(
                        selected = state.tab == tab,
                        onClick = { viewModel.onTabSelected(tab) },
                        icon = { Icon(painterResource(icon), contentDescription = null) },
                        label = { Text(stringResource(label)) },
                    )
                }
            }
        },
    ) { insets ->
        AnimatedContent(
            targetState = state.tab to state.searching,
            modifier = Modifier.fillMaxSize().padding(insets),
            label = "Folda sections",
        ) { (tab, searching) ->
            when {
                !searching && tab == HomeTab.Home -> Dashboard(appName, state, choose, viewModel::onSearchOpened, viewModel::onCategorySelected,
                    onShowFiles = { viewModel.onTabSelected(HomeTab.Files) },
                )
                searching || tab == HomeTab.Files -> FileBrowser(
                    state, searching, choose, viewModel::onQueryChanged,
                    viewModel::onSearchOpened, viewModel::onSearchClosed,
                    onClearCategory = { viewModel.onCategorySelected(null) },
                )
                else -> EmptyFavorites { viewModel.onTabSelected(HomeTab.Files) }
            }
        }
    }
}

@Composable
private fun EmptyFavorites(showFiles: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
            Icon(painterResource(R.drawable.ic_favorite), null, Modifier.padding(24.dp).size(40.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.favorites_empty), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        FilledTonalButton(onClick = showFiles) { Text(stringResource(R.string.go_to_files)) }
    }
}
