package com.rawatsayang.app.ui.screens.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rawatsayang.app.data.model.UserRole
import com.rawatsayang.app.ui.components.repositoryViewModel
import com.rawatsayang.app.ui.screens.keluarga.KeluargaMainScreen
import com.rawatsayang.app.ui.screens.perawat.PerawatMainScreen

@Composable
fun AuthFlow(modifier: Modifier = Modifier) {
    val viewModel: AuthViewModel = repositoryViewModel { AuthViewModel(it) }

    when (val state = viewModel.currentScreen) {
        is AuthScreenState.Login -> LoginScreen(
            modifier = modifier,
            isLoading = viewModel.isLoading,
            errorMessage = viewModel.errorMessage,
            onRoleSelected = viewModel::selectRole,
        )

        is AuthScreenState.Credentials -> CredentialScreen(
            modifier = modifier,
            role = state.role,
            isLoading = viewModel.isLoading,
            errorMessage = viewModel.errorMessage,
            onLogin = { username, password -> viewModel.login(state.role, username, password) },
            onBack = viewModel::backToRoleSelection,
            onInputChanged = viewModel::clearError,
        )

        is AuthScreenState.Success -> when (state.account.role) {
            UserRole.PERAWAT -> PerawatMainScreen(
                account = state.account,
                modifier = modifier,
                onLogout = viewModel::logout,
            )
            UserRole.KELUARGA -> KeluargaMainScreen(
                account = state.account,
                modifier = modifier,
                onLogout = viewModel::logout,
            )
        }
    }
}
