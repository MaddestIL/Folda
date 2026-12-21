package com.folda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.folda.app.data.files.AndroidFileRepository
import com.folda.app.ui.home.HomeRoute
import com.folda.app.ui.home.HomeViewModel
import com.folda.app.ui.theme.FoldaTheme

class MainActivity : ComponentActivity() {
    private val homeViewModel by viewModels<HomeViewModel> {
        viewModelFactory {
            initializer {
                HomeViewModel(
                    repository = AndroidFileRepository(application.contentResolver),
                    savedStateHandle = createSavedStateHandle(),
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = homeViewModel
        setContent {
            FoldaTheme { HomeRoute(viewModel) }
        }
    }
}
