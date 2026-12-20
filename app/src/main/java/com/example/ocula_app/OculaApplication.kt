package com.example.ocula_app

import android.app.Application
import com.example.ocula_app.di.AppContainer

class OculaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}