package com.example.ternak.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternak.repositori.RepositoryDataTernak
import kotlinx.coroutines.launch

sealed interface StatusUiRegister {
    object Idle : StatusUiRegister
    object Loading : StatusUiRegister
    object Success : StatusUiRegister
    data class Error(val pesan: String) : StatusUiRegister
}

class RegisterViewModel(
    private val repositoryDataTernak: RepositoryDataTernak
) : ViewModel() {

    var username by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var statusUiRegister: StatusUiRegister by mutableStateOf(StatusUiRegister.Idle)
        private set

    fun updateUsername(input: String) { username = input }
    fun updateEmail(input: String) { email = input }
    fun updatePassword(input: String) { password = input }

    fun register() {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            statusUiRegister = StatusUiRegister.Error("Semua kolom wajib diisi")
            return
        }
        viewModelScope.launch {
            statusUiRegister = StatusUiRegister.Loading
            try {
                val response = repositoryDataTernak.register(username, email, password)
                if (response.isSuccessful) {
                    statusUiRegister = StatusUiRegister.Success
                } else {
                    statusUiRegister = StatusUiRegister.Error("Registrasi gagal: Email/username sudah terpakai")
                }
            } catch (e: Exception) {
                statusUiRegister = StatusUiRegister.Error("Koneksi gagal: ${e.message}")
            }
        }
    }
}