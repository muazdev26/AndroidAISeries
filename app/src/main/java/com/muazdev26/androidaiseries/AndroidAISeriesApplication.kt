package com.muazdev26.androidaiseries

import android.app.Application

class AndroidAISeriesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NetworkStatus.initialize(this)
        AppCheckProviderInstaller.install()
    }
}