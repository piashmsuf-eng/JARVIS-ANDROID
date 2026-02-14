package com.jarvis.chatbot

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.chatbot.ai.ChatMessage
import com.jarvis.chatbot.ai.GroqAIClient
import com.jarvis.chatbot.voice.JarvisTTS
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var groqClient: GroqAIClient
    private lateinit var jarvisTTS: JarvisTTS
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val prefs = getSharedPreferences("jarvis_prefs", Context.MODE_PRIVATE)
        val apiKey = prefs.getString("groq_api_key", "") ?: ""
        
        groqClient = GroqAIClient(apiKey)
        jarvisTTS = JarvisTTS(this)

        setContent {
            JarvisTheme {
                ChatScreen(
                    groqClient = groqClient,
                    jarvisTTS = jarvisTTS,
                    prefs = prefs
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        jarvisTTS.shutdown()
    }
}

@Composable
fun JarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF4A90E2),
            background = Color(0xFF0A0E27),
            surface = Color(0xFF1A1F3A),
            onPrimary = Color.White,
            onBackground = Color(0xFFE0E6F0),
            onSurface = Color(0xFFE0E6F0)
        ),
        content = content
    )
}

@Composable
fun ChatScreen(
    groqClient: GroqAIClient,
    jarvisTTS: JarvisTTS,
    prefs: android.content.SharedPreferences
) {
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var voiceEnabled by remember { mutableStateOf(prefs.getBoolean("voice_enabled", true)) }
    var isSpeaking by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        jarvisTTS.setOnSpeakingStateChanged { speaking ->
            isSpeaking = speaking
        }
    }

    if (showSettings) {
        SettingsScreen(
            prefs = prefs,
            onBack = { showSettings = false },
            onVoiceToggle = { enabled ->
                voiceEnabled = enabled
                if (!enabled) jarvisTTS.stop()
            }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "JARVIS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (isSpeaking) {
                                Icon(
                                    Icons.Default.GraphicEq,
                                    contentDescription = "Speaking",
                                    tint = Color(0xFF4A90E2),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            voiceEnabled = !voiceEnabled
                            prefs.edit().putBoolean("voice_enabled", voiceEnabled).apply()
                            if (!voiceEnabled) jarvisTTS.stop()
                        }) {
                            Icon(
                                if (voiceEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Toggle Voice",
                                tint = if (voiceEnabled) Color(0xFF4A90E2) else Color.Gray
                            )
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Settings, "Settings")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1A1F3A),
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            containerColor = Color(0xFF0A0E27)
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Messages list
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            WelcomeView(onSuggestionClick = { suggestion ->
                                inputText = suggestion
                            })
                        }
                    } else {
                        items(messages) { message ->
                            MessageBubble(message)
                        }
                    }
                    
                    if (isLoading) {
                        item {
                            TypingIndicator()
                        }
                    }
                }

                // Input field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A1F3A))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ask JARVIS anything...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF4A90E2),
                            unfocusedBorderColor = Color(0xFF2A3F5A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color(0xFF4A90E2)
                        ),
                        enabled = !isLoading
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isLoading) {
                                val userMessage = inputText
                                messages = messages + ChatMessage("user", userMessage)
                                inputText = ""
                                isLoading = true

                                scope.launch {
                                    val response = groqClient.chat(userMessage, messages.dropLast(1))
                                    isLoading = false
                                    
                                    response.onSuccess { text ->
                                        messages = messages + ChatMessage("assistant", text)
                                        if (voiceEnabled) {
                                            jarvisTTS.speak(text)
                                        }
                                        scope.launch {
                                            listState.animateScrollToItem(messages.size - 1)
                                        }
                                    }.onFailure {
                                        messages = messages + ChatMessage("assistant", "Sorry, I couldn't process that. Please check your API key in Settings.")
                                    }
                                }
                            }
                        },
                        enabled = inputText.isNotBlank() && !isLoading,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color(0xFF4A90E2),
                            disabledContainerColor = Color.Gray
                        )
                    ) {
                        Icon(Icons.Default.Send, "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.role == "user") Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (message.role == "user") Color(0xFF4A90E2) else Color(0xFF1A1F3A),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.content,
                modifier = Modifier.padding(12.dp),
                color = Color.White
            )
        }
    }
}

@Composable
fun WelcomeView(onSuggestionClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        Icon(
            Icons.Default.SmartToy,
            contentDescription = "JARVIS",
            modifier = Modifier.size(80.dp),
            tint = Color(0xFF4A90E2)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Hello, I'm JARVIS",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Your intelligent assistant",
            fontSize = 16.sp,
            color = Color.Gray
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Try asking:",
            fontSize = 14.sp,
            color = Color.Gray
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        val suggestions = listOf(
            "Tell me about yourself",
            "What can you help me with?",
            "Tell me a joke"
        )
        
        suggestions.forEach { suggestion ->
            SuggestionChip(
                onClick = { onSuggestionClick(suggestion) },
                label = { Text(suggestion) },
                modifier = Modifier.padding(vertical = 4.dp),
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = Color(0xFF1A1F3A),
                    labelColor = Color(0xFF4A90E2)
                )
            )
        }
    }
}

@Composable
fun TypingIndicator() {
    Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("JARVIS is typing", color = Color.Gray, fontSize = 14.sp)
        Spacer(modifier = Modifier.width(8.dp))
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = Color(0xFF4A90E2)
        )
    }
}

@Composable
fun SettingsScreen(
    prefs: android.content.SharedPreferences,
    onBack: () -> Unit,
    onVoiceToggle: (Boolean) -> Unit
) {
    var apiKey by remember { mutableStateOf(prefs.getString("groq_api_key", "") ?: "") }
    var showKey by remember { mutableStateOf(false) }
    var voiceEnabled by remember { mutableStateOf(prefs.getBoolean("voice_enabled", true)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1F3A),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF0A0E27)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Groq API Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = apiKey,
                onValueChange = {
                    apiKey = it
                    prefs.edit().putString("groq_api_key", it).apply()
                },
                label = { Text("Groq API Key", color = Color.Gray) },
                placeholder = { Text("gsk_...") },
                visualTransformation = if (showKey) androidx.compose.ui.text.input.VisualTransformation.None 
                    else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            if (showKey) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            "Toggle visibility",
                            tint = Color.Gray
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF4A90E2),
                    unfocusedBorderColor = Color(0xFF2A3F5A),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "Get your free API key from: https://console.groq.com/keys",
                fontSize = 12.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = voiceEnabled,
                    onCheckedChange = {
                        voiceEnabled = it
                        prefs.edit().putBoolean("voice_enabled", it).apply()
                        onVoiceToggle(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF4A90E2),
                        checkedTrackColor = Color(0xFF2A3F5A)
                    )
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Voice Output", color = Color.White, fontSize = 16.sp)
                    Text("Enable JARVIS voice responses", color = Color.Gray, fontSize = 12.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Divider(color = Color(0xFF2A3F5A))
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("About", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text("JARVIS AI Chatbot", color = Color.Gray)
            Text("Version 1.0.0", color = Color.Gray, fontSize = 12.sp)
            Text("Powered by Groq AI", color = Color.Gray, fontSize = 12.sp)
        }
    }
}
