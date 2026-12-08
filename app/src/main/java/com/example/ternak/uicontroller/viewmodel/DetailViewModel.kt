package com.example.ternak.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternak.modeldata.DataTernak
import com.example.ternak.repositori.RepositoryDataTernak
import com.example.ternak.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

sealed interface StatusUiDetail {
    data class Success(val satuTernak: DataTernak) : StatusUiDetail
    object Error : StatusUiDetail
    object Loading : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataTernak: RepositoryDataTernak
) : ViewModel() {

    private val idTernak: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])
    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    init {
        getSatuTernak()
    }

    fun getSatuTernak() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            statusUiDetail = try {
                StatusUiDetail.Success(satuTernak = repositoryDataTernak.getTernakById(idTernak))
            } catch (e: IOException) {
                StatusUiDetail.Error
            } catch (e: HttpException) {
                StatusUiDetail.Error
            }
        }
    }

    suspend fun hapusSatuTernak() {
        val resp: Response<Void> = repositoryDataTernak.deleteTernak(idTernak)
        if (resp.isSuccessful) {
            println("Sukses Hapus Data Ternak")
        } else {
            println("Gagal Hapus Data: ${resp.errorBody()?.string()}")
        }
    }
}