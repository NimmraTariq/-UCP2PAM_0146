package com.example.ucp2_ternakku.di

import android.content.Context
import com.example.ucp2_ternakku.data.local.TokenManager
import com.example.ucp2_ternakku.data.remote.ApiService
import com.example.ucp2_ternakku.data.remote.RetrofitClient
import com.example.ucp2_ternakku.data.repository.AuthRepository
import com.example.ucp2_ternakku.data.repository.HewanRepository

class AppContainer(context: Context) {
    val tokenManager: TokenManager = TokenManager(context.applicationContext)
    val apiService: ApiService = RetrofitClient.createApiService(tokenManager)
    val authRepository: AuthRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository: HewanRepository = HewanRepository(apiService, tokenManager)
}
