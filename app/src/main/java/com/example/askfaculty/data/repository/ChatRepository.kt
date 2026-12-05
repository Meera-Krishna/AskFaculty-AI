package com.example.askfaculty.data.repository

import com.example.askfaculty.data.ai.GeminiAIService
import com.example.askfaculty.data.model.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ChatRepository {

    private val _messages = MutableStateFlow<List<Message>>(
        listOf(
            Message(
                messageId = "welcome_msg",
                sender = "ai",
                message = "Hello! I am your AskFaculty AI Academic Tutor. How can I help you with your studies, code, or concepts today?"
            )
        )
    )
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    suspend fun sendMessage(prompt: String): Result<String> {
        val userMsg = Message(
            messageId = "user_${System.currentTimeMillis()}",
            sender = "user",
            message = prompt
        )
        _messages.value = _messages.value + userMsg

        val aiResult = GeminiAIService.askDoubt(prompt)
        aiResult.fold(
            onSuccess = { reply ->
                val aiMsg = Message(
                    messageId = "ai_${System.currentTimeMillis()}",
                    sender = "ai",
                    message = reply
                )
                _messages.value = _messages.value + aiMsg
            },
            onFailure = { error ->
                val aiErrorMsg = Message(
                    messageId = "ai_${System.currentTimeMillis()}",
                    sender = "ai",
                    message = "Sorry, I encountered an issue processing your request: ${error.localizedMessage}"
                )
                _messages.value = _messages.value + aiErrorMsg
            }
        )
        return aiResult
    }

    fun clearHistory() {
        _messages.value = listOf(
            Message(
                messageId = "welcome_msg",
                sender = "ai",
                message = "Hello! I am your AskFaculty AI Academic Tutor. How can I help you with your studies, code, or concepts today?"
            )
        )
    }
}
