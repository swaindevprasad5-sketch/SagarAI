package com.sagar.ai.data

enum class AssistantState {
    SLEEPING,
    LISTENING,
    THINKING_EXECUTING
}

enum class LanguageMode(val label: String, val code: String) {
    ENGLISH("EN", "en-IN"),
    HINDI("हिन्दी", "hi-IN"),
    HINGLISH("HING", "en-IN")
}

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val text: String,
    val isUser: Boolean,
    val toolUsed: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class ToolResult(
    val success: Boolean,
    val toolName: String,
    val message: String
)
