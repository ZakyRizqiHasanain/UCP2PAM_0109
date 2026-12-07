package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.ApiErrorResponse
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.SessionManager
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.IOException

sealed interface StatusAuth {
    object Idle : StatusAuth
    object Loading : StatusAuth
    data class Success(val message: String) : StatusAuth
    data class Error(val message: String) : StatusAuth
}

class AuthViewModel(
    private val repositoryTernak: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    var username by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set

    var statusAuth: StatusAuth by mutableStateOf(StatusAuth.Idle)
        private set

    private val jsonParser = Json { ignoreUnknownKeys = true }

    fun updateUsername(value: String) {
        username = value
    }

    fun updateEmail(value: String) {
        email = value
    }

    fun updatePassword(value: String) {
        password = value
    }

    fun resetStatus() {
        statusAuth = StatusAuth.Idle
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun login() {
        if (email.isBlank() || password.isBlank()) {
            statusAuth = StatusAuth.Error("Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            statusAuth = StatusAuth.Loading
            try {
                val response = repositoryTernak.login(
                    LoginRequest(email = email.trim(), password = password)
                )
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    sessionManager.saveSession(
                        token = body.token,
                        userId = body.user.id,
                        username = body.user.username
                    )
                    statusAuth = StatusAuth.Success(body.message)
                } else {
                    val errText = response.errorBody()?.string()
                    val msg = try {
                        val errObj = errText?.let { jsonParser.decodeFromString<ApiErrorResponse>(it) }
                        errObj?.errors?.firstOrNull()?.msg ?: errObj?.message
                    } catch (e: Exception) {
                        null
                    }
                    statusAuth = StatusAuth.Error(msg ?: "Login gagal (${response.code()})")
                }
            } catch (e: IOException) {
                statusAuth = StatusAuth.Error("Gagal terhubung ke server")
            } catch (e: Exception) {
                statusAuth = StatusAuth.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun register() {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        if (cleanUsername.length < 3 || cleanUsername.contains(" ")) {
            statusAuth = StatusAuth.Error("Username minimal 3 karakter dan tanpa spasi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            statusAuth = StatusAuth.Error("Format email tidak valid")
            return
        }
        if (password.length < 8) {
            statusAuth = StatusAuth.Error("Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            statusAuth = StatusAuth.Loading
            try {
                val response = repositoryTernak.register(
                    RegisterRequest(
                        username = cleanUsername,
                        email = cleanEmail,
                        password = password
                    )
                )
                if (response.isSuccessful) {
                    statusAuth = StatusAuth.Success(
                        response.body()?.message ?: "Registrasi berhasil, silakan login"
                    )
                } else {
                    val errText = response.errorBody()?.string()
                    val msg = try {
                        val errObj = errText?.let { jsonParser.decodeFromString<ApiErrorResponse>(it) }
                        errObj?.errors?.firstOrNull()?.msg ?: errObj?.message
                    } catch (e: Exception) {
                        null
                    }
                    statusAuth = StatusAuth.Error(msg ?: "Registrasi gagal (${response.code()})")
                }
            } catch (e: IOException) {
                statusAuth = StatusAuth.Error("Gagal terhubung ke server")
            } catch (e: Exception) {
                statusAuth = StatusAuth.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }
}