package com.example.ucp2_ternakku.data.repository

import com.example.ucp2_ternakku.data.remote.model.ApiErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ApiErrorParser {
    private val gson = Gson()

    fun <T> parseHttpError(response: Response<T>, isAuthEndpoint: Boolean = false): Resource.Error {
        val code = response.code()
        val rawError = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        val parsedMessage = parseServerMessage(rawError)

        val message = when (code) {
            400 -> parsedMessage ?: "Permintaan tidak valid. Periksa kembali data yang diisi."
            401 -> parsedMessage ?: if (isAuthEndpoint) {
                "Email atau password salah."
            } else {
                "Sesi tidak valid. Silakan login kembali."
            }
            403 -> parsedMessage ?: "Sesi Anda telah berakhir. Silakan login kembali."
            404 -> parsedMessage ?: "Data yang diminta tidak ditemukan."
            in 500..599 -> parsedMessage ?: "Terjadi kesalahan pada server ($code). Coba lagi nanti."
            else -> parsedMessage ?: "Terjadi kesalahan jaringan (HTTP $code)."
        }

        val isUnauthorized = !isAuthEndpoint && (code == 401 || code == 403)
        return Resource.Error(
            message = message,
            statusCode = code,
            isUnauthorized = isUnauthorized
        )
    }

    fun parseException(e: Throwable): Resource.Error {
        val message = when (e) {
            is SocketTimeoutException ->
                "Koneksi ke server timeout. Pastikan backend berjalan dan jaringan stabil."
            is UnknownHostException ->
                "Tidak dapat menjangkau server. Periksa koneksi internet atau alamat server."
            is ConnectException ->
                "Gagal terhubung ke server. Pastikan backend Node.js sedang berjalan."
            is JsonSyntaxException, is JsonParseException ->
                "Format respons dari server tidak valid."
            is IOException ->
                "Gangguan koneksi jaringan. Periksa koneksi Anda dan coba lagi."
            else ->
                e.localizedMessage ?: "Terjadi kesalahan yang tidak terduga."
        }
        return Resource.Error(message = message)
    }

    private fun parseServerMessage(rawBody: String?): String? {
        if (rawBody.isNullOrBlank()) return null
        return try {
            val errorObj = gson.fromJson(rawBody, ApiErrorResponse::class.java)
            when {
                !errorObj?.message.isNullOrBlank() -> errorObj.message
                !errorObj?.errors.isNullOrEmpty() -> {
                    errorObj.errors.mapNotNull { it.msg }.joinToString("\n").ifBlank { null }
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}
