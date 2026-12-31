package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppViewModel
import com.example.ui.LifeBuilderRoot
import com.example.ui.theme.LifeBuilderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel(factory = AppViewModel.Factory(application))
            val state by vm.uiState.collectAsStateWithLifecycle()
            LifeBuilderTheme(
                language = state.prefs.language,
                themeMode = state.prefs.themeMode
            ) {
                LifeBuilderRoot(viewModel = vm)
            }
        }
    }
}
