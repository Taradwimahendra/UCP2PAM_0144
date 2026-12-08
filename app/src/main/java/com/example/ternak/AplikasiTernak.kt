package com.example.ternak

import android.app.Application
import com.example.ternak.repositori.ContainerApp
import com.example.ternak.repositori.DefaultContainerApp

class  AplikasiTernak : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}