package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.ApiErrorResponse
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.modeldata.toUiStateHewan
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.SessionManager
import com.example.ternakku.uicontroller.routes.DestinasiEdit
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.IOException

class EditViewModel(
    savedStateHandle: SavedStateHandle,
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

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])
    private val jsonParser = Json { ignoreUnknownKeys = true }
    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    init {
        loadDetailHewan()
    }

    fun loadDetailHewan() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = repositoryTernak.getSatuHewan(idHewan)
                if (response.code() == 401 || response.code() == 403) {
                    sessionManager.clearSession()
                    isUnauthorized = true
                } else if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!.data
                    uiStateHewan = data.toUiStateHewan(isEntryValid = true)
                } else {
                    val errText = response.errorBody()?.string()
                    val msg = try {
                        errText?.let { jsonParser.decodeFromString<ApiErrorResponse>(it).message }
                    } catch (e: Exception) {
                        null
                    }
                    errorMessage = msg ?: "Gagal memuat detail (${response.code()})"
                }
            } catch (e: IOException) {
                errorMessage = "Tidak dapat terhubung ke server"
            } catch (e: Exception) {
                errorMessage = e.message ?: "Terjadi kesalahan"
            } finally {
                isLoading = false
            }
        }
    }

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

    suspend fun editSatuHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Lengkapi nama, jenis, harga (> 0), dan format tanggal YYYY-MM-DD"
            return false
        }

        isLoading = true
        errorMessage = null
        return try {
            val response = repositoryTernak.editSatuHewan(
                id = idHewan,
                request = uiStateHewan.detailHewan.toHewanRequest()
            )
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
                errorMessage = msg ?: "Gagal mengubah data (${response.code()})"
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