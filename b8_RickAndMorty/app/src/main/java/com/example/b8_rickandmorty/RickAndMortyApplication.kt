package com.example.b8_rickandmorty

import android.app.Application
import com.example.b8_rickandmorty.di.AppContainer
import com.example.b8_rickandmorty.di.DefaultAppContainer

class RickAndMortyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}
