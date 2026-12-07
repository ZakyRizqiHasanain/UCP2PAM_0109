package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.ApiErrorResponse
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.SessionManager
import kotlinx.serialization.json.Json
import java.io.IOException

class EntryViewModel(
    private val repositoryTernak: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isUnauthorized by mutableStateOf(false)
        private set

    private val jsonParser = Json { ignoreUnknownKeys = true }
    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        val hargaValid = (uiState.harga.toIntOrNull() ?: 0) > 0
        val tanggalValid = uiState.tanggalLahir.isBlank() || dateRegex.matches(uiState.tanggalLahir.trim())
        return uiState.nama.isNotBlank() && uiState.jenis.isNotBlank() && hargaValid && tanggalValid
    }

    fun updateUiState(detailHewan: DetailHewan) {
        errorMessage = null
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
    }

    suspend fun addHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Lengkapi nama, jenis, harga (> 0), dan format tanggal YYYY-MM-DD"
            return false
        }

        isLoading = true
        errorMessage = null
        return try {
            val response = repositoryTernak.postDataHewan(uiStateHewan.detailHewan.toHewanRequest())
            if (response.code() == 401 || response.code() == 403) {
                sessionManager.clearSession()
                isUnauthorized = true
                false
            } else if (response.isSuccessful) {
                true
            } else {
                val errText = response.errorBody()?.string()
                val msg = try {
                    errText?.let { jsonParser.decodeFromString<ApiErrorResponse>(it).message }
                } catch (e: Exception) {
                    null
                }
                errorMessage = msg ?: "Gagal menambah data (${response.code()})"
                false
            }
        } catch (e: IOException) {
            errorMessage = "Tidak dapat terhubung ke server"
            false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Terjadi kesalahan"
            false
        } finally {
            isLoading = false
        }
    }
}