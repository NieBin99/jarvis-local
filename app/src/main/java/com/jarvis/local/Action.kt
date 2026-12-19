package com.jarvis.local

sealed class Action {
    data class Tap(val x: Float, val y: Float) : Action()
    data class TapText(val text: String) : Action()
    data class Swipe(val x1: Float, val y1: Float, val x2: Float, val y2: Float) : Action()
    data class Input(val text: String) : Action()
    data class OpenApp(val packageName: String) : Action()
    data class Wait(val ms: Long) : Action()
    object Back : Action()
    object Home : Action()
    object Recents : Action()
    object Lock : Action()
}

data class ActionPlan(
    val description: String,
    val actions: List<Action>,
    val needConfirm: Boolean = false
)
