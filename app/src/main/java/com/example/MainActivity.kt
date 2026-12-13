package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.AppLanguage
import com.example.ui.NurStoreApp
import com.example.ui.NurStoreViewModel
import com.example.ui.theme.NurStoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val nurViewModel: NurStoreViewModel = viewModel()
            val state by nurViewModel.uiState.collectAsStateWithLifecycle()
            NurStoreTheme(
                darkTheme = state.session.darkMode,
                isBengali = state.session.language == AppLanguage.BENGALI
            ) {
                NurStoreApp(viewModel = nurViewModel)
            }
        }
    }
}
