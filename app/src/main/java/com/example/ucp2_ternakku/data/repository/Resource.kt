package com.example.ucp2_ternakku.data.repository

sealed class Resource<out T> {
    data class Success<T>(val data: T, val message: String? = null) : Resource<T>()
    data class Error(
        val message: String,
        val statusCode: Int? = null,
        val isUnauthorized: Boolean = false
    ) : Resource<Nothing>()
}
