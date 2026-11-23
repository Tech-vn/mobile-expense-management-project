package com.example.chitieu

import android.app.Application
import com.example.chitieu.di.AppModule

class ChiTieuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
    }
}
