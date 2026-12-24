package com.example.a9_tasks

import android.app.Application
import com.example.a9_tasks.di.AppContainer
import com.example.a9_tasks.di.DefaultAppContainer

class TasksApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
