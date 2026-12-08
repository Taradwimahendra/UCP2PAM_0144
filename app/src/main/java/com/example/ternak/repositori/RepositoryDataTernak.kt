package com.example.ternak.repositori

import com.example.ternak.apiservice.ServiceApiTernak
import com.example.ternak.modeldata.DataTernak
import com.example.ternak.modeldata.LoginRequest
import com.example.ternak.modeldata.LoginResponse
import com.example.ternak.modeldata.RegisterRequest
import retrofit2.Response

interface RepositoryDataTernak {
    suspend fun login(email: String, password: String): Response<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Response<Void>
    suspend fun getAllTernak(): List<DataTernak>
    suspend fun getTernakById(id: Int): DataTernak
    suspend fun postTernak(dataTernak: DataTernak): Response<Void>
    suspend fun updateTernak(id: Int, dataTernak: DataTernak): Response<Void>
    suspend fun deleteTernak(id: Int): Response<Void>
}

class JaringanRepositoryDataTernak(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryDataTernak {

    override suspend fun login(email: String, password: String): Response<LoginResponse> =
        serviceApiTernak.login(LoginRequest(email, password))

    override suspend fun register(username: String, email: String, password: String): Response<Void> =
        serviceApiTernak.register(RegisterRequest(username, email, password))

    override suspend fun getAllTernak(): List<DataTernak> =
        serviceApiTernak.getAllTernak().data

    override suspend fun getTernakById(id: Int): DataTernak =
        serviceApiTernak.getTernakById(id).data

    override suspend fun postTernak(dataTernak: DataTernak): Response<Void> =
        serviceApiTernak.postTernak(dataTernak)

    override suspend fun updateTernak(id: Int, dataTernak: DataTernak): Response<Void> =
        serviceApiTernak.updateTernak(id, dataTernak)

    override suspend fun deleteTernak(id: Int): Response<Void> =
        serviceApiTernak.deleteTernak(id)
}