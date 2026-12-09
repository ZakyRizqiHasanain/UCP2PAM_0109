package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.isValidInput
import com.example.ternakku.modeldata.parseApiErrorMessage
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.SessionManager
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

    fun updateUiState(detailHewan: DetailHewan) {
        errorMessage = null
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = detailHewan.isValidInput()
        )
    }

    suspend fun addHewan(): Boolean {
        if (!uiStateHewan.detailHewan.isValidInput()) {
            errorMessage = "Lengkapi nama, jenis (hanya huruf), harga (> 0), dan format tanggal YYYY-MM-DD"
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
                val msg = parseApiErrorMessage(response.errorBody()?.string())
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