package com.jarvis.local

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.util.Log

class FloatBallService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatView: ImageView
    private var params: WindowManager.LayoutParams? = null
    private var lastX = 0f
    private var lastY = 0f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        floatView = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_media_play) // 临时图标
            visibility = View.VISIBLE
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 300
        }

        floatView.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastX = event.rawX
                    lastY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params?.x = (event.rawX - floatView.width / 2).toInt()
                    params?.y = (event.rawY - floatView.height / 2).toInt()
                    windowManager.updateViewLayout(floatView, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    Log.i("FloatBall", "悬浮球被点击")
                    true
                }
                else -> false
            }
        }

        windowManager.addView(floatView, params)
        Log.i("FloatBallService", "悬浮球已创建")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::floatView.isInitialized) {
            windowManager.removeView(floatView)
        }
    }
}
