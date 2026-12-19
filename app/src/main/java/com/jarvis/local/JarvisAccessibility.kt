package com.jarvis.local

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibility : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // 屏幕变化时自动回调，后续用于页面感知
    }

    override fun onInterrupt() {
        Log.w("JarvisA11y", "无障碍服务被中断")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.i("JarvisA11y", "无障碍服务已连接")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    // ===== 读屏：获取当前页面所有可交互节点 =====
    fun getClickableNodes(): List<NodeInfo> {
        val root = rootInActiveWindow ?: return emptyList()
        val result = mutableListOf<NodeInfo>()
        collectNodes(root, result)
        return result
    }

    private fun collectNodes(node: AccessibilityNodeInfo, list: MutableList<NodeInfo>) {
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (child.isClickable || child.isEditable || child.isScrollable) {
                val rect = Rect()
                child.getBoundsInScreen(rect)
                list.add(
                    NodeInfo(
                        text = child.text?.toString() ?: "",
                        contentDesc = child.contentDescription?.toString() ?: "",
                        className = child.className?.toString() ?: "",
                        bounds = rect,
                        isClickable = child.isClickable,
                        isEditable = child.isEditable
                    )
                )
            }
            collectNodes(child, list)
        }
    }

    // ===== 点击指定坐标 =====
    fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
            .build()
        dispatchGesture(gesture, null, null)
    }

    // ===== 点击文字匹配的元素 =====
    fun tapByText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val nodes = root.findAccessibilityNodeInfosByText(text)
        for (node in nodes) {
            if (node.isClickable) {
                val rect = Rect()
                node.getBoundsInScreen(rect)
                tap(rect.centerX().toFloat(), rect.centerY().toFloat())
                return true
            }
            // 尝试点击父节点
            var parent = node.parent
            while (parent != null) {
                if (parent.isClickable) {
                    val rect = Rect()
                    parent.getBoundsInScreen(rect)
                    tap(rect.centerX().toFloat(), rect.centerY().toFloat())
                    return true
                }
                parent = parent.parent
            }
        }
        return false
    }

    // ===== 滑动 =====
    fun swipe(startX: Float, startY: Float, endX: Float, endY: Float, duration: Long = 300) {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()
        dispatchGesture(gesture, null, null)
    }

    // ===== 输入文字 =====
    fun inputText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
            ?: root.findAccessibilityNodeInfosByText("").firstOrNull { it.isEditable }
        return if (focused != null) {
            val args = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
            }
            focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        } else {
            false
        }
    }

    // ===== 全局动作 =====
    fun pressBack() = performGlobalAction(GLOBAL_ACTION_BACK)
    fun pressHome() = performGlobalAction(GLOBAL_ACTION_HOME)
    fun pressRecents() = performGlobalAction(GLOBAL_ACTION_RECENTS)
    fun lockScreen() = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)

    // ===== 获取当前前台包名 =====
    fun getCurrentPackage(): String {
        return rootInActiveWindow?.packageName?.toString() ?: ""
    }

    // ===== 获取当前屏幕文字（用于LLM理解页面）=====
    fun getScreenText(): String {
        val root = rootInActiveWindow ?: return ""
        val sb = StringBuilder()
        collectText(root, sb)
        return sb.toString()
    }

    private fun collectText(node: AccessibilityNodeInfo, sb: StringBuilder) {
        node.text?.let { sb.appendLine(it) }
        node.contentDescription?.let { sb.appendLine(it) }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectText(child, sb)
        }
    }

    data class NodeInfo(
        val text: String,
        val contentDesc: String,
        val className: String,
        val bounds: Rect,
        val isClickable: Boolean,
        val isEditable: Boolean
    )

    companion object {
        var instance: JarvisAccessibility? = null
            private set
    }
}
