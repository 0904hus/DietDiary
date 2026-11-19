package com.example.dietdiary

import android.app.Application

/** 앱 시작 시 [AppContainer]에 Context를 넘겨 준다. */
class DietDiaryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}