package com.example.ucp2_ternakku.data.repository

import com.example.ucp2_ternakku.data.local.TokenManager
import com.example.ucp2_ternakku.data.remote.ApiService
import com.example.ucp2_ternakku.data.remote.model.HewanDto
import com.example.ucp2_ternakku.data.remote.model.HewanRequest

class HewanRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun getAllHewan(): Resource<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    Resource.Error("Respons server kosong.")
                } else {
                    Resource.Success(
                        data = body.data.orEmpty(),
                        message = body.message
                    )
                }
            } else {
                handleErrorResponse(response)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseException(e)
        }
    }

    suspend fun getHewanById(id: Int): Resource<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful) {
                val body = response.body()
                val hewan = body?.data
                if (hewan == null) {
                    Resource.Error("Data hewan tidak ditemukan.")
                } else {
                    Resource.Success(data = hewan, message = body.message)
                }
            } else {
                handleErrorResponse(response)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseException(e)
        }
    }

    suspend fun createHewan(request: HewanRequest): Resource<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                val body = response.body()
                val created = body?.data
                if (created == null) {
                    Resource.Error("Gagal membaca data hewan yang baru ditambahkan.")
                } else {
                    Resource.Success(
                        data = created,
                        message = body.message ?: "Data berhasil ditambahkan!"
                    )
                }
            } else {
                handleErrorResponse(response)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseException(e)
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val updated = body?.data
                if (updated == null) {
                    Resource.Error("Gagal membaca data hewan yang diperbarui.")
                } else {
                    Resource.Success(
                        data = updated,
                        message = body.message ?: "Update berhasil"
                    )
                }
            } else {
                handleErrorResponse(response)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseException(e)
        }
    }

    suspend fun deleteHewan(id: Int): Resource<Unit> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                val body = response.body()
                Resource.Success(
                    data = Unit,
                    message = body?.message ?: "Data hewan berhasil dihapus"
                )
            } else {
                handleErrorResponse(response)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseException(e)
        }
    }

    private suspend fun <T> handleErrorResponse(response: retrofit2.Response<T>): Resource.Error {
        val error = ApiErrorParser.parseHttpError(response, isAuthEndpoint = false)
        if (error.isUnauthorized) {
            tokenManager.clearSession()
        }
        return error
    }
}
