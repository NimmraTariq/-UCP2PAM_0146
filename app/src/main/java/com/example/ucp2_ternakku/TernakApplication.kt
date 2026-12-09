package com.example.ucp2_ternakku

import android.app.Application
import com.example.ucp2_ternakku.di.AppContainer

class TernakApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
