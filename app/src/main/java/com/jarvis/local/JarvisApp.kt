package com.jarvis.local

import android.app.Application
import android.util.Log

class JarvisApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.i("JarvisApp", "贾维斯已启动")
    }
}
