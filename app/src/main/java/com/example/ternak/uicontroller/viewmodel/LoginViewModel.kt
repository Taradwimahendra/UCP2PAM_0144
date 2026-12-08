package com.example.ternak.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternak.repositori.RepositoryDataTernak
import com.example.ternak.repositori.SessionManager
import kotlinx.coroutines.launch

sealed interface StatusUiLogin {
    object Idle : StatusUiLogin
    object Loading : StatusUiLogin
    object Success : StatusUiLogin
    data class Error(val pesan: String) : StatusUiLogin
}

class LoginViewModel(
    private val repositoryDataTernak: RepositoryDataTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var statusUiLogin: StatusUiLogin by mutableStateOf(StatusUiLogin.Idle)
        private set

    fun updateEmail(input: String) { email = input }
    fun updatePassword(input: String) { password = input }

    fun login() {
        viewModelScope.launch {
            statusUiLogin = StatusUiLogin.Loading
            try {
                val response = repositoryDataTernak.login(email, password)
                val body = response.body()
                val jwtToken = body?.token ?: body?.accessToken
                if (response.isSuccessful && !jwtToken.isNullOrEmpty()) {
                    sessionManager.saveAuthToken(jwtToken)
                    statusUiLogin = StatusUiLogin.Success
                } else {
                    statusUiLogin = StatusUiLogin.Error("Login gagal: Email atau password salah")
                }
            } catch (e: Exception) {
                statusUiLogin = StatusUiLogin.Error("Terjadi kesalahan koneksi: ${e.message}")
            }
        }
    }
}