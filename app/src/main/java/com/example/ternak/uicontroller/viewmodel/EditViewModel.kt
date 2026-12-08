package com.example.ternak.uicontroller.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternak.modeldata.DetailTernak
import com.example.ternak.modeldata.UIStateTernak
import com.example.ternak.modeldata.toDataTernak
import com.example.ternak.modeldata.toUIStateTernak
import com.example.ternak.repositori.RepositoryDataTernak
import com.example.ternak.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import retrofit2.Response

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataTernak: RepositoryDataTernak
) : ViewModel() {

    var uiStateTernak by mutableStateOf(UIStateTernak())
        private set

    private val idTernak: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            uiStateTernak = repositoryDataTernak.getTernakById(idTernak)
                .toUIStateTernak(true)
        }
    }

    fun updateUiState(detailTernak: DetailTernak) {
        uiStateTernak = UIStateTernak(
            detailTernak = detailTernak,
            isEntryValid = validasiInput(detailTernak)
        )
    }

    private fun validasiInput(uiState: DetailTernak = uiStateTernak.detailTernak): Boolean {
        return with(uiState) {
            nama.isNotBlank() && jenis.isNotBlank() && harga.isNotBlank()
        }
    }

    suspend fun editSatuTernak() {
        if (validasiInput(uiStateTernak.detailTernak)) {
            val call: Response<Void> = repositoryDataTernak.updateTernak(
                idTernak,
                uiStateTernak.detailTernak.toDataTernak()
            )
            if (call.isSuccessful) {
                println("Update Sukses")
            } else {
                println("Update Error: ${call.errorBody()?.string()}")
            }
        }
    }
}