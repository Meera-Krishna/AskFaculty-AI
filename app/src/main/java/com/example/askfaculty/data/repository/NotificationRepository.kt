package com.example.askfaculty.data.repository

import com.example.askfaculty.data.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificationRepository {

    private val _notifications = MutableStateFlow<List<Notification>>(
        listOf(
            Notification(
                notificationId = "notif_1",
                recipientUid = "all",
                title = "Welcome to AskFaculty AI!",
                message = "Your university academic AI portal is active. Use AI Tutor for doubts and Quiz Generator to test your knowledge.",
                type = "general"
            )
        )
    )
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    fun addNotification(notif: Notification) {
        val list = _notifications.value.toMutableList()
        list.add(0, notif)
        _notifications.value = list
    }

    fun markAsRead(notifId: String) {
        val list = _notifications.value.map {
            if (it.notificationId == notifId) it.copy(isRead = true) else it
        }
        _notifications.value = list
    }
}
