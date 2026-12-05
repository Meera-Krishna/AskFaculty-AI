package com.example.askfaculty.data.repository

import com.example.askfaculty.data.model.User
import com.example.askfaculty.local.LocalPreferences

object UserRepository {

    private var currentUser: User? = null

    fun setCurrentUser(user: User) {
        currentUser = user
        LocalPreferences.saveActiveUserSession(user)
    }

    fun getCurrentUser(): User? {
        if (currentUser == null) {
            currentUser = LocalPreferences.getActiveUserSession()
        }
        return currentUser
    }

    fun clearCurrentUser() {
        currentUser = null
        LocalPreferences.clearActiveUserSession()
    }
}
