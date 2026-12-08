package com.example.ternak.apiservice

import com.example.ternak.modeldata.DataTernak
import com.example.ternak.modeldata.LoginRequest
import com.example.ternak.modeldata.LoginResponse
import com.example.ternak.modeldata.RegisterRequest
import com.example.ternak.modeldata.ResponseTernakDetail
import com.example.ternak.modeldata.ResponseTernakList
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiTernak {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<Void>

    @GET("api/v1/hewan")
    suspend fun getAllTernak(): ResponseTernakList

    @GET("api/v1/hewan/{id}")
    suspend fun getTernakById(@Path("id") id: Int): ResponseTernakDetail

    @POST("api/v1/hewan")
    suspend fun postTernak(@Body dataTernak: DataTernak): Response<Void>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateTernak(@Path("id") id: Int, @Body dataTernak: DataTernak): Response<Void>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteTernak(@Path("id") id: Int): Response<Void>
}