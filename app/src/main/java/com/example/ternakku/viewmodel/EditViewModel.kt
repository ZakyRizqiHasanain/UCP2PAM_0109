package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.isValidInput
import com.example.ternakku.modeldata.parseApiErrorMessage
import com.example.ternakku.modeldata.toDetailHewan
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.SessionManager
import com.example.ternakku.uicontroller.routes.DestinasiEdit
import kotlinx.coroutines.launch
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
                    val detail = response.body()!!.data.toDetailHewan()
                    uiStateHewan = UIStateHewan(
                        detailHewan = detail,
                        isEntryValid = detail.isValidInput()
                    )
                } else {
                    val msg = parseApiErrorMessage(response.errorBody()?.string())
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

    fun updateUiState(detailHewan: DetailHewan) {
        errorMessage = null
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = detailHewan.isValidInput()
        )
    }

    suspend fun editSatuHewan(): Boolean {
        if (!uiStateHewan.detailHewan.isValidInput()) {
            errorMessage = "Lengkapi nama, jenis (hanya huruf), harga (> 0), dan format tanggal YYYY-MM-DD"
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
                val msg = parseApiErrorMessage(response.errorBody()?.string())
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