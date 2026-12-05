package com.example.askfaculty.data.model

data class Conversation(
    val conversationId: String = "",
    val userId: String = "",
    val title: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Message(
    val messageId: String = "",
    val conversationId: String = "",
    val sender: String = "user", // "user" or "ai"
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
