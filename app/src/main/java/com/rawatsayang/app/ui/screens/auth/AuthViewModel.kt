package com.rawatsayang.app.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rawatsayang.app.data.model.UserAccount
import com.rawatsayang.app.data.model.UserRole
import com.rawatsayang.app.data.repository.RawatSayangRepository
import kotlinx.coroutines.launch

sealed interface AuthScreenState {
    data object Login : AuthScreenState                       // pilih peran
    data class Credentials(val role: UserRole) : AuthScreenState // input username & password
    data class Success(val account: UserAccount) : AuthScreenState
}

class AuthViewModel(private val repository: RawatSayangRepository) : ViewModel() {

    var currentScreen by mutableStateOf<AuthScreenState>(AuthScreenState.Login)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun selectRole(role: UserRole) {
        errorMessage = null
        currentScreen = AuthScreenState.Credentials(role)
    }

    fun backToRoleSelection() {
        errorMessage = null
        currentScreen = AuthScreenState.Login
    }

    fun clearError() {
        errorMessage = null
    }

    fun login(role: UserRole, username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            errorMessage = "Nama pengguna dan kata sandi wajib diisi"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val account = repository.login(role, username, password)
            isLoading = false
            if (account != null) {
                currentScreen = AuthScreenState.Success(account)
            } else {
                errorMessage = "Nama pengguna atau kata sandi salah"
            }
        }
    }

    fun logout() {
        errorMessage = null
        currentScreen = AuthScreenState.Login
    }
}
