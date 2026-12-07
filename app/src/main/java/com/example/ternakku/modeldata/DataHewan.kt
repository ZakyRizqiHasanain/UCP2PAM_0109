package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@kotlinx.serialization.Serializable
data class DataHewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

@kotlinx.serialization.Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

@kotlinx.serialization.Serializable
data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<DataHewan> = emptyList()
)

@kotlinx.serialization.Serializable
data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: DataHewan
)

@Serializable
data class BaseMessageResponse(
    val success: Boolean = true,
    val message: String
)