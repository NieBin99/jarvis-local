package com.jarvis.local

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 简单布局，不用XML
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(60, 120, 60, 60)
        }

        val title = TextView(this).apply {
            text = "贾维斯 · 全本地语音助理"
            textSize = 22f
            setPadding(0, 0, 0, 40)
        }

        val statusA11y = TextView(this).apply {
            text = "无障碍服务：${if (isA11yEnabled()) "已开启 ✅" else "未开启 ❌"}"
            textSize = 16f
            setPadding(0, 20, 0, 20)
        }

        val statusOverlay = TextView(this).apply {
            text = "悬浮窗权限：${if (Settings.canDrawOverlays(this@MainActivity)) "已开启 ✅" else "未开启 ❌"}"
            textSize = 16f
            setPadding(0, 20, 0, 20)
        }

        val btnA11y = Button(this).apply {
            text = "开启无障碍服务"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                Toast.makeText(this@MainActivity, "找到「贾维斯」并开启", Toast.LENGTH_LONG).show()
            }
        }

        val btnOverlay = Button(this).apply {
            text = "开启悬浮窗权限"
            setOnClickListener {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        }

        val btnStart = Button(this).apply {
            text = "启动悬浮球"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity, "请先开启悬浮窗权限", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!isA11yEnabled()) {
                    Toast.makeText(this@MainActivity, "请先开启无障碍服务", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                startForegroundService(Intent(this@MainActivity, FloatBallService::class.java))
                Toast.makeText(this@MainActivity, "悬浮球已启动", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(title)
        layout.addView(statusA11y)
        layout.addView(statusOverlay)
        layout.addView(btnA11y)
        layout.addView(btnOverlay)
        layout.addView(btnStart)

        setContentView(layout)
    }

    private fun isA11yEnabled(): Boolean {
        val am = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        return am.getEnabledAccessibilityServiceList(AccessibilityServiceInfoDefault).any {
            it.resolveInfo.serviceInfo.packageName == packageName
        }
    }

    private companion object {
        val AccessibilityServiceInfoDefault = android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
    }
}
