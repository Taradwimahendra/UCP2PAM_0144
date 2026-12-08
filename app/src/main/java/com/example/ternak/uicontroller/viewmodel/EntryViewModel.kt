package com.example.ternak.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternak.modeldata.DetailTernak
import com.example.ternak.modeldata.UIStateTernak
import com.example.ternak.modeldata.toDataTernak
import com.example.ternak.repositori.RepositoryDataTernak
import retrofit2.Response

class EntryViewModel(
    private val repositoryDataTernak: RepositoryDataTernak
) : ViewModel() {

    var uiStateTernak by mutableStateOf(UIStateTernak())
        private set

    private fun validasiInput(uiState: DetailTernak = uiStateTernak.detailTernak): Boolean {
        return with(uiState) {
            nama.isNotBlank() && jenis.isNotBlank() && harga.isNotBlank()
        }
    }

    fun updateUiState(detailTernak: DetailTernak) {
        uiStateTernak = UIStateTernak(
            detailTernak = detailTernak,
            isEntryValid = validasiInput(detailTernak)
        )
    }

    suspend fun addTernak() {
        if (validasiInput()) {
            val response: Response<Void> =
                repositoryDataTernak.postTernak(uiStateTernak.detailTernak.toDataTernak())
            if (response.isSuccessful) {
                println("Sukses Tambah Data Ternak")
            } else {
                println("Gagal Tambah Data: ${response.errorBody()?.string()}")
            }
        }
    }
}