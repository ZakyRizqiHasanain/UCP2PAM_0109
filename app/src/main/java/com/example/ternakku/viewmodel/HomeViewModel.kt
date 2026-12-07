package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.ApiErrorResponse
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.SessionManager
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.IOException
import kotlin.collections.filter

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    data class Error(val message: String) : StatusUiHewan
    object Unauthorized : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryTernak: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var pesanAksi by mutableStateOf<String?>(null)
        private set

    private var semuaHewan: List<DataHewan> = emptyList()
    private val jsonParser = Json { ignoreUnknownKeys = true }

    init {
        loadHewan()
    }

    fun getUsername(): String = sessionManager.getUsername() ?: "Peternak"

    fun updateSearchQuery(query: String) {
        searchQuery = query
        if (listHewan is StatusUiHewan.Success) {
            terapkanFilter()
        }
    }

    private fun terapkanFilter() {
        val hasil = if (searchQuery.isBlank()) {
            semuaHewan
        } else {
            semuaHewan.filter {
                it.nama.contains(searchQuery, ignoreCase = true) ||
                        it.jenis.contains(searchQuery, ignoreCase = true)
            }
        }
        listHewan = StatusUiHewan.Success(hasil)
    }

    fun loadHewan() {
        viewModelScope.launch {
            listHewan = StatusUiHewan.Loading
            try {
                val response = repositoryTernak.getDataHewan()
                if (response.code() == 401 || response.code() == 403) {
                    sessionManager.clearSession()
                    listHewan = StatusUiHewan.Unauthorized
                    return@launch
                }
                if (response.isSuccessful && response.body() != null) {
                    semuaHewan = response.body()!!.data
                    terapkanFilter()
                } else {
                    val errText = response.errorBody()?.string()
                    val msg = try {
                        errText?.let { jsonParser.decodeFromString<ApiErrorResponse>(it).message }
                    } catch (e: Exception) {
                        null
                    }
                    listHewan = StatusUiHewan.Error(msg ?: "Gagal memuat data (${response.code()})")
                }
            } catch (e: IOException) {
                listHewan = StatusUiHewan.Error("Tidak dapat terhubung ke server")
            } catch (e: Exception) {
                listHewan = StatusUiHewan.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun hapusHewan(id: Int) {
        viewModelScope.launch {
            try {
                val response = repositoryTernak.hapusSatuHewan(id)
                if (response.code() == 401 || response.code() == 403) {
                    sessionManager.clearSession()
                    listHewan = StatusUiHewan.Unauthorized
                    return@launch
                }
                if (response.isSuccessful) {
                    pesanAksi = response.body()?.message ?: "Data hewan berhasil dihapus"
                    loadHewan()
                } else {
                    val errText = response.errorBody()?.string()
                    val msg = try {
                        errText?.let { jsonParser.decodeFromString<ApiErrorResponse>(it).message }
                    } catch (e: Exception) {
                        null
                    }
                    pesanAksi = msg ?: "Gagal menghapus data (${response.code()})"
                }
            } catch (e: IOException) {
                pesanAksi = "Tidak dapat terhubung ke server"
            } catch (e: Exception) {
                pesanAksi = e.message ?: "Gagal menghapus data"
            }
        }
    }

    fun clearPesanAksi() {
        pesanAksi = null
    }

    fun logout() {
        sessionManager.clearSession()
    }
}