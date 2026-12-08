package com.example.ternak.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- MODEL AUTH (Account.model.js) ---
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String? = null,
    val accessToken: String? = null
)

// --- MODEL HEWAN TERNAK (Hewan.model.js) ---
@Serializable
data class DataTernak(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

@Serializable
data class ResponseTernakList(
    val success: Boolean = true,
    val message: String = "",
    val data: List<DataTernak> = emptyList()
)

@Serializable
data class ResponseTernakDetail(
    val success: Boolean = true,
    val message: String = "",
    val data: DataTernak
)

// --- UI STATE & DETAIL ---
data class UIStateTernak(
    val detailTernak: DetailTernak = DetailTernak(),
    val isEntryValid: Boolean = false
)

data class DetailTernak(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

fun DetailTernak.toDataTernak(): DataTernak = DataTernak(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status.ifBlank { "tersedia" }
)

fun DataTernak.toUIStateTernak(isEntryValid: Boolean = false): UIStateTernak = UIStateTernak(
    detailTernak = this.toDetailTernak(),
    isEntryValid = isEntryValid
)

fun DataTernak.toDetailTernak(): DetailTernak = DetailTernak(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)