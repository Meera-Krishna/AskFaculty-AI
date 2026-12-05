package com.example.askfaculty.viewmodel

import androidx.lifecycle.ViewModel
import com.example.askfaculty.data.model.Notification
import com.example.askfaculty.data.repository.NotificationRepository
import kotlinx.coroutines.flow.StateFlow

class NotificationViewModel : ViewModel() {

    val notifications: StateFlow<List<Notification>> = NotificationRepository.notifications

    fun markAsRead(notificationId: String) {
        NotificationRepository.markAsRead(notificationId)
    }
}
