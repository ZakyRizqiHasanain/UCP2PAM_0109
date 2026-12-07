package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.ApiErrorResponse
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.SessionManager
import com.example.ternakku.uicontroller.routes.DestinasiDetail
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.IOException

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    data class Error(val message: String) : StatusUIDetail
    object Unauthorized : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTernak: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var errorDelete by mutableStateOf<String?>(null)
        private set

    private val jsonParser = Json { ignoreUnknownKeys = true }

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            try {
                val response = repositoryTernak.getSatuHewan(idHewan)
                if (response.code() == 401 || response.code() == 403) {
                    sessionManager.clearSession()
                    statusUIDetail = StatusUIDetail.Unauthorized
                    return@launch
                }
                if (response.isSuccessful && response.body() != null) {
                    statusUIDetail = StatusUIDetail.Success(response.body()!!.data)
                } else {
                    val errText = response.errorBody()?.string()
                    val msg = try {
                        errText?.let { jsonParser.decodeFromString<ApiErrorResponse>(it).message }
                    } catch (e: Exception) {
                        null
                    }
                    statusUIDetail = StatusUIDetail.Error(msg ?: "Data tidak ditemukan (${response.code()})")
                }
            } catch (e: IOException) {
                statusUIDetail = StatusUIDetail.Error("Tidak dapat terhubung ke server")
            } catch (e: Exception) {
                statusUIDetail = StatusUIDetail.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    suspend fun hapusSatuHewan(): Boolean {
        errorDelete = null
        return try {
            val response = repositoryTernak.hapusSatuHewan(idHewan)
            if (response.code() == 401 || response.code() == 403) {
                sessionManager.clearSession()
                statusUIDetail = StatusUIDetail.Unauthorized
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
                errorDelete = msg ?: "Gagal menghapus data (${response.code()})"
                false
            }
        } catch (e: IOException) {
            errorDelete = "Tidak dapat terhubung ke server"
            false
        } catch (e: Exception) {
            errorDelete = e.message ?: "Gagal menghapus data"
            false
        }
    }
}