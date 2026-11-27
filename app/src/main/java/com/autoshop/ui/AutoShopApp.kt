package com.autoshop.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import com.autoshop.data.repository.FirebaseAuthRepository
import com.autoshop.ui.authentication.viewmodel.AuthViewModel
import com.autoshop.ui.authentication.viewmodel.AuthViewModelFactory
import com.autoshop.ui.navigation.AutoShopNavHost
import com.autoshop.ui.theme.AutoShopTheme

@Composable
fun AutoShopApp(
    authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(FirebaseAuthRepository())
    )
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    AutoShopTheme {
        AutoShopNavHost(
            uiState = uiState,
            authViewModel = authViewModel
        )
    }
}
