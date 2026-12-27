package com.sagar.ai.ai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import com.sagar.ai.data.ToolResult

class ToolRegistry(private val context: Context) {

    fun executeTool(toolName: String, params: Map<String, String>): ToolResult {
        return try {
            when (toolName) {
                "open_app" -> {
                    val pkg = params["package"] ?: return ToolResult(false, toolName, "Missing package name")
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launchIntent)
                        ToolResult(true, toolName, "Opened ${params["label"] ?: pkg}.")
                    } else {
                        ToolResult(false, toolName, "App not installed or restricted on this device.")
                    }
                }
                "open_camera" -> {
                    val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    ToolResult(true, toolName, "Camera opened.")
                }
                "open_gallery" -> {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        type = "image/*"
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    ToolResult(true, toolName, "Gallery opened.")
                }
                "web_search" -> {
                    val query = params["query"] ?: ""
                    val url = "https://www.google.com/search?q=" + Uri.encode(query)
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    ToolResult(true, toolName, "Searched Google for: $query")
                }
                else -> ToolResult(false, toolName, "Tool '$toolName' is queued for a future phase.")
            }
        } catch (e: Exception) {
            ToolResult(false, toolName, "Action failed: ${e.localizedMessage}")
        }
    }
}
