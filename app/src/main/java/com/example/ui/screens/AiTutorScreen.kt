package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Content
import com.example.data.GeminiRepository
import com.example.data.Part
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AiTutorViewModel : ViewModel() {
    private val repository = GeminiRepository()
    
    private val _messages = MutableStateFlow<List<Content>>(emptyList())
    val messages: StateFlow<List<Content>> = _messages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        // Initial greeting
        val initialGreeting = Content(
            role = "model",
            parts = listOf(Part(text = "Bonjour ! Je suis ton tuteur IA personnel. Comment puis-je t'aider aujourd'hui dans tes études ?"))
        )
        _messages.value = listOf(initialGreeting)
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val userMessage = Content(
            role = "user",
            parts = listOf(Part(text = text))
        )
        _messages.value = _messages.value + userMessage
        _isLoading.value = true
        
        viewModelScope.launch {
            val responseText = repository.generateResponse(_messages.value)
            val botMessage = Content(
                role = "model",
                parts = listOf(Part(text = responseText))
            )
            _messages.value = _messages.value + botMessage
            _isLoading.value = false
        }
    }
}

@Composable
fun AiTutorScreen(viewModel: AiTutorViewModel = viewModel()) {
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var inputText by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Tuteur IA",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = false
        ) {
            items(messages) { message ->
                val isUser = message.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .fillMaxWidth(0.8f)
                    ) {
                        Text(
                            text = message.parts.firstOrNull()?.text ?: "",
                            modifier = Modifier.padding(12.dp),
                            color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            if (isLoading) {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input"),
                placeholder = { Text("Pose ta question ici...") },
                shape = MaterialTheme.shapes.large
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { 
                    viewModel.sendMessage(inputText)
                    inputText = ""
                },
                modifier = Modifier.testTag("send_button"),
                enabled = !isLoading && inputText.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Envoyer",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
