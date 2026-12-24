package com.example.sem_pogoda

import android.app.Application
import com.example.sem_pogoda.di.AppContainer
import com.example.sem_pogoda.di.DefaultAppContainer

class SemPogodaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
