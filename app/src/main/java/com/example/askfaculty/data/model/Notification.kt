package com.example.askfaculty.data.model

data class Notification(
    val notificationId: String = "",
    val recipientUid: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "general", // "query_reply", "account_approval", "general"
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
