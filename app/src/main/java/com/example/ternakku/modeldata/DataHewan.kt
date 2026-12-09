package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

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

data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

private val jenisHewanRegex = Regex("^[a-zA-Z\\s]+$")

fun isValidJenisHewan(jenis: String): Boolean =
    jenis.isNotBlank() && jenisHewanRegex.matches(jenis.trim())

fun parseTanggalKeMillis(tanggal: String): Long? = try {
    if (tanggal.isBlank()) null
    else LocalDate.parse(tanggal.trim()).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
} catch (_: DateTimeParseException) {
    null
}

fun isValidTanggalLahir(tanggal: String): Boolean {
    if (tanggal.isBlank()) return true
    return try {
        !LocalDate.parse(tanggal.trim()).isAfter(LocalDate.now())
    } catch (_: DateTimeParseException) {
        false
    }
}

fun DetailHewan.isValidInput(): Boolean {
    val hargaValid = (harga.toIntOrNull() ?: 0) > 0
    return nama.isNotBlank() && isValidJenisHewan(jenis) && hargaValid && isValidTanggalLahir(tanggalLahir)
}

fun DetailHewan.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

fun DataHewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)