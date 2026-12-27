package com.sagar.ai.ai

import com.sagar.ai.data.ChatMessage
import com.sagar.ai.data.LanguageMode
import kotlinx.coroutines.delay

class BrainEngine(private val toolRegistry: ToolRegistry) {

    // Replace with your own secure HTTPS backend proxy URL when deploying Phase 5
    private val backendEndpoint: String = ""

    suspend fun processInput(
        userText: String,
        history: List<ChatMessage>,
        language: LanguageMode
    ): ChatMessage {
        delay(450)
        val lower = userText.lowercase().trim()

        if (lower.contains("hey, i am sagar") || lower.contains("hey i am sagar")) {
            return ChatMessage(
                text = "Hello Sagar! I'm ready. What would you like me to do?",
                isUser = false
            )
        }

        return when {
            lower.contains("whatsapp") && (lower.contains("open") || lower.contains("kholo")) -> {
                val res = toolRegistry.executeTool(
                    "open_app",
                    mapOf("package" to "com.whatsapp", "label" to "WhatsApp")
                )
                replyForTool(res, language, "WhatsApp khol raha hoon.", "Opening WhatsApp now.")
            }
            lower.contains("youtube") && (lower.contains("open") || lower.contains("kholo")) -> {
                val res = toolRegistry.executeTool(
                    "open_app",
                    mapOf("package" to "com.google.android.youtube", "label" to "YouTube")
                )
                replyForTool(res, language, "YouTube khol raha hoon.", "Opening YouTube now.")
            }
            lower.contains("camera") || (lower.contains("photo") && lower.contains("take")) -> {
                val res = toolRegistry.executeTool("open_camera", emptyMap())
                replyForTool(res, language, "Camera open kar raha hoon.", "Opening your camera now.")
            }
            lower.contains("gallery") || lower.contains("photos") -> {
                val res = toolRegistry.executeTool("open_gallery", emptyMap())
                replyForTool(res, language, "Gallery khol raha hoon.", "Opening your gallery now.")
            }
            lower.contains("search") || lower.contains("dhoondho") -> {
                val query = userText
                    .replace(Regex("(?i)(internet par|google par|search karo|search for|search|dhoondho)"), "")
                    .trim()
                    .ifEmpty { userText }
                val res = toolRegistry.executeTool("web_search", mapOf("query" to query))
                replyForTool(
                    res,
                    language,
                    "\"$query\" ke liye Google par search kar diya hai.",
                    "I've launched a web search for \"$query\"."
                )
            }
            lower.contains("alarm") || lower.contains("jagana") -> {
                ChatMessage(
                    text = if (language == LanguageMode.HINDI || language == LanguageMode.HINGLISH) {
                        "Alarm tool Phase 4 mein poori tarah wire hoga. Abhi ke liye main aapki command note kar raha hoon: \"$userText\"."
                    } else {
                        "Alarm creation is wired in Phase 4 with full confirmation. Noted: \"$userText\"."
                    },
                    isUser = false,
                    toolUsed = "alarm_pending_phase4"
                )
            }
            else -> {
                val modeNote = when (language) {
                    LanguageMode.HINDI -> "मैंने आपकी बात समझी: \"$userText\"। (Secure AI API backend connect karne ke baad main free-form deep answers dunga.)"
                    LanguageMode.HINGLISH -> "Samajh gaya Sagar: \"$userText\". Abhi main camera, gallery, WhatsApp, YouTube, aur Google search directly chala sakta hoon."
                    LanguageMode.ENGLISH -> "Got it, Sagar: \"$userText\". Right now I can directly launch Camera, Gallery, WhatsApp, YouTube, and Web Search. Full LLM reasoning connects via your secure backend in Phase 5."
                }
                ChatMessage(text = modeNote, isUser = false)
            }
        }
    }

    private fun replyForTool(
        result: com.sagar.ai.data.ToolResult,
        language: LanguageMode,
        hinglishOk: String,
        englishOk: String
    ): ChatMessage {
        val text = if (result.success) {
            if (language == LanguageMode.ENGLISH) englishOk else hinglishOk
        } else {
            "Sorry Sagar, I couldn't complete that: ${result.message}"
        }
        return ChatMessage(text = text, isUser = false, toolUsed = result.toolName)
    }
}
