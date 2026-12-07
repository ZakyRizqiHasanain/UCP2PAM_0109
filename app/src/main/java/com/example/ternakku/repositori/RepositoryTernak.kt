package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.BaseMessageResponse
import com.example.ternakku.modeldata.HewanListResponse
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.HewanSingleResponse
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import retrofit2.Response

interface RepositoryTernak {
    suspend fun register(request: RegisterRequest): Response<RegisterResponse>
    suspend fun login(request: LoginRequest): Response<LoginResponse>
    suspend fun getDataHewan(): Response<HewanListResponse>
    suspend fun getSatuHewan(id: Int): Response<HewanSingleResponse>
    suspend fun postDataHewan(request: HewanRequest): Response<HewanSingleResponse>
    suspend fun editSatuHewan(id: Int, request: HewanRequest): Response<HewanSingleResponse>
    suspend fun hapusSatuHewan(id: Int): Response<BaseMessageResponse>
}

class JaringanRepositoryTernak(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryTernak {

    override suspend fun register(request: RegisterRequest): Response<RegisterResponse> =
        serviceApiTernak.register(request)

    override suspend fun login(request: LoginRequest): Response<LoginResponse> =
        serviceApiTernak.login(request)

    override suspend fun getDataHewan(): Response<HewanListResponse> =
        serviceApiTernak.getAllHewan()

    override suspend fun getSatuHewan(id: Int): Response<HewanSingleResponse> =
        serviceApiTernak.getHewanById(id)

    override suspend fun postDataHewan(request: HewanRequest): Response<HewanSingleResponse> =
        serviceApiTernak.createHewan(request)

    override suspend fun editSatuHewan(id: Int, request: HewanRequest): Response<HewanSingleResponse> =
        serviceApiTernak.updateHewan(id, request)

    override suspend fun hapusSatuHewan(id: Int): Response<BaseMessageResponse> =
        serviceApiTernak.deleteHewan(id)
}