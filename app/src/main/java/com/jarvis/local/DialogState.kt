package com.jarvis.local

enum class DialogState {
    IDLE,       // 待机
    LISTENING,  // 正在听
    THINKING,   // 正在想
    EXECUTING,  // 正在执行
    SPEAKING,   // 正在播报
    CONFIRMING  // 等待确认
}
