package com.sagar.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sagar.ai.ai.BrainEngine
import com.sagar.ai.ai.ToolRegistry
import com.sagar.ai.data.AssistantState
import com.sagar.ai.data.ChatMessage
import com.sagar.ai.data.LanguageMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SagarAiScreen()
        }
    }
}

private val BgDark = Color(0xFF070B14)
private val SurfaceDark = Color(0xFF111827)
private val AccentBlue = Color(0xFF3B82F6)
private val AccentPurple = Color(0xFF8B5CF6)
private val TextPrimary = Color(0xFFF3F4F6)
private val TextSecondary = Color(0xFF9CA3AF)

@Composable
fun SagarAiScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val brain = remember { BrainEngine(ToolRegistry(context)) }

    var state by remember { mutableStateOf(AssistantState.SLEEPING) }
    var language by remember { mutableStateOf(LanguageMode.HINGLISH) }
    var inputText by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    text = "Hello Sagar! I'm ready. Say or type \"Camera kholo\", \"WhatsApp kholo\", or \"Search hydraulic pump failure\".",
                    isUser = false
                )
            )
        )
    }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun sendMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        inputText = ""
        messages = messages + ChatMessage(text = clean, isUser = true)
        state = AssistantState.THINKING_EXECUTING
        scope.launch {
            val reply = brain.processInput(clean, messages, language)
            messages = messages + reply
            state = AssistantState.SLEEPING
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "SAGAR AI",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = when (state) {
                        AssistantState.SLEEPING -> "Sleeping • Wake: \"Hey, I am Sagar\""
                        AssistantState.LISTENING -> "Listening..."
                        AssistantState.THINKING_EXECUTING -> "Thinking & Executing..."
                    },
                    color = when (state) {
                        AssistantState.SLEEPING -> TextSecondary
                        AssistantState.LISTENING -> AccentBlue
                        AssistantState.THINKING_EXECUTING -> AccentPurple
                    },
                    fontSize = 12.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .border(1.dp, AccentBlue.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .clickable {
                            language = when (language) {
                                LanguageMode.ENGLISH -> LanguageMode.HINDI
                                LanguageMode.HINDI -> LanguageMode.HINGLISH
                                LanguageMode.HINGLISH -> LanguageMode.ENGLISH
                            }
                        }
                ) {
                    Text(
                        text = language.label,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                IconButton(onClick = { /* Phase 6 Settings & Privacy */ }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextSecondary)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.Center
        ) {
            AiOrb(state = state) {
                state = if (state == AssistantState.LISTENING) {
                    AssistantState.SLEEPING
                } else {
                    AssistantState.LISTENING
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Type in Hindi, Hinglish, or English…", color = TextSecondary, fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPurple,
                    unfocusedBorderColor = SurfaceDark,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        sendMessage(inputText)
                    } else {
                        state = if (state == AssistantState.LISTENING) AssistantState.SLEEPING else AssistantState.LISTENING
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AccentBlue, AccentPurple)))
            ) {
                Icon(
                    imageVector = if (inputText.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                    contentDescription = "Send or Listen",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun AiOrb(state: AssistantState, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = when (state) {
            AssistantState.SLEEPING -> 1.02f
            AssistantState.LISTENING -> 1.16f
            AssistantState.THINKING_EXECUTING -> 1.10f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    AssistantState.SLEEPING -> 2200
                    AssistantState.LISTENING -> 700
                    AssistantState.THINKING_EXECUTING -> 500
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val gradient = Brush.radialGradient(
        colors = when (state) {
            AssistantState.SLEEPING -> listOf(AccentBlue.copy(alpha = 0.7f), AccentPurple.copy(alpha = 0.3f), BgDark)
            AssistantState.LISTENING -> listOf(AccentBlue, AccentPurple.copy(alpha = 0.7f), BgDark)
            AssistantState.THINKING_EXECUTING -> listOf(AccentPurple, AccentBlue.copy(alpha = 0.8f), BgDark)
        }
    )

    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(pulse)
            .clip(CircleShape)
            .background(gradient)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AccentBlue, AccentPurple)))
        )
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isUser) 18.dp else 4.dp,
                        bottomEnd = if (message.isUser) 4.dp else 18.dp
                    )
                )
                .background(if (message.isUser) AccentBlue.copy(alpha = 0.25f) else SurfaceDark)
                .border(
                    width = 1.dp,
                    color = if (message.isUser) AccentBlue.copy(alpha = 0.5f) else AccentPurple.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isUser) 18.dp else 4.dp,
                        bottomEnd = if (message.isUser) 4.dp else 18.dp
                    )
                )
                .padding(12.dp)
        ) {
            Text(text = message.text, color = TextPrimary, fontSize = 14.sp)
            if (message.toolUsed != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tool: ${message.toolUsed}",
                    color = AccentPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
