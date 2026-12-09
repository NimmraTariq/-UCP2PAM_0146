package com.example.ucp2_ternakku.data.remote

import com.example.ucp2_ternakku.BuildConfig

object ApiConfig {
    // Configured in app/build.gradle.kts (http://localhost:3000/ via adb reverse tcp:3000 tcp:3000)
    const val BASE_URL: String = BuildConfig.BASE_URL
    const val CONNECT_TIMEOUT_SECONDS: Long = 15L
    const val READ_TIMEOUT_SECONDS: Long = 20L
    const val WRITE_TIMEOUT_SECONDS: Long = 20L
}
