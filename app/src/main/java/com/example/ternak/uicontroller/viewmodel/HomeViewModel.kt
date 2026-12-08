package com.example.ternak.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternak.modeldata.DataTernak
import com.example.ternak.repositori.RepositoryDataTernak
import com.example.ternak.repositori.SessionManager
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface StatusUiTernak {
    data class Success(val ternak: List<DataTernak> = listOf()) : StatusUiTernak
    object Error : StatusUiTernak
    object Loading : StatusUiTernak
}

class HomeViewModel(
    private val repositoryDataTernak: RepositoryDataTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    private var semuaDataTernak: List<DataTernak> = emptyList()

    var listTernak: StatusUiTernak by mutableStateOf(StatusUiTernak.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    init {
        loadTernak()
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        val hasilFilter = if (newQuery.isBlank()) {
            semuaDataTernak
        } else {
            semuaDataTernak.filter {
                it.nama.contains(newQuery, ignoreCase = true) ||
                        it.jenis.contains(newQuery, ignoreCase = true) ||
                        it.status.contains(newQuery, ignoreCase = true)
            }
        }
        listTernak = StatusUiTernak.Success(hasilFilter)
    }

    fun loadTernak() {
        viewModelScope.launch {
            listTernak = StatusUiTernak.Loading
            listTernak = try {
                semuaDataTernak = repositoryDataTernak.getAllTernak()
                StatusUiTernak.Success(semuaDataTernak)
            } catch (e: IOException) {
                StatusUiTernak.Error
            } catch (e: HttpException) {
                StatusUiTernak.Error
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        sessionManager.clearSession()
        onLoggedOut()
    }
}