package com.example.askfaculty.local

import android.content.Context
import android.content.SharedPreferences
import com.example.askfaculty.data.model.User
import com.example.askfaculty.utils.Constants
import org.json.JSONObject

object LocalPreferences {

    private const val PREF_NAME = "askfaculty_disk_db"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        }
    }

    fun saveGeminiApiKey(key: String) {
        prefs?.edit()?.putString("gemini_api_key", key.trim())?.apply()
    }

    fun getGeminiApiKey(): String {
        val saved = prefs?.getString("gemini_api_key", null)
        return if (!saved.isNullOrBlank()) saved else Constants.GEMINI_API_KEY
    }

    fun saveUserAccount(
        institution: String,
        idNumber: String,
        role: String,
        password: String,
        profile: Map<String, Any>
    ) {
        val key = "${institution.trim().lowercase()}|${idNumber.trim().lowercase()}|${role.trim().lowercase()}"
        val json = JSONObject(profile + ("password" to password)).toString()
        prefs?.edit()?.putString("user_$key", json)?.apply()

        // Dual-index by ID number and role so lookup succeeds regardless of institution spacing variations
        val idKey = "${idNumber.trim().lowercase()}|${role.trim().lowercase()}"
        prefs?.edit()?.putString("id_user_$idKey", json)?.apply()
    }

    fun getUserAccount(
        institution: String,
        idNumber: String,
        role: String
    ): JSONObject? {
        val key = "${institution.trim().lowercase()}|${idNumber.trim().lowercase()}|${role.trim().lowercase()}"
        val jsonStr = prefs?.getString("user_$key", null)
        if (jsonStr != null) {
            try {
                return JSONObject(jsonStr)
            } catch (_: Exception) {}
        }
        
        val idKey = "${idNumber.trim().lowercase()}|${role.trim().lowercase()}"
        val fallbackJsonStr = prefs?.getString("id_user_$idKey", null) ?: return null
        return try {
            JSONObject(fallbackJsonStr)
        } catch (_: Exception) {
            null
        }
    }

    fun saveActiveUserSession(user: User) {
        val json = JSONObject(
            mapOf(
                "uid" to user.uid,
                "fullName" to user.fullName,
                "email" to user.email,
                "phone" to user.phone,
                "institution" to user.institution,
                "idNumber" to user.idNumber,
                "department" to user.department,
                "role" to user.role,
                "course" to user.course,
                "year" to user.year,
                "semester" to user.semester,
                "designation" to user.designation,
                "verificationStatus" to user.verificationStatus,
                "profileImageUrl" to user.profileImageUrl
            )
        ).toString()
        prefs?.edit()?.putString("active_session", json)?.apply()
    }

    fun getActiveUserSession(): User? {
        val jsonStr = prefs?.getString("active_session", null) ?: return null
        return try {
            val obj = JSONObject(jsonStr)
            User(
                uid = obj.optString("uid"),
                fullName = obj.optString("fullName"),
                email = obj.optString("email"),
                phone = obj.optString("phone"),
                institution = obj.optString("institution"),
                idNumber = obj.optString("idNumber"),
                department = obj.optString("department"),
                role = obj.optString("role"),
                course = obj.optString("course"),
                year = obj.optString("year"),
                semester = obj.optString("semester"),
                designation = obj.optString("designation"),
                verificationStatus = obj.optString("verificationStatus", "approved"),
                profileImageUrl = obj.optString("profileImageUrl")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun clearActiveUserSession() {
        prefs?.edit()?.remove("active_session")?.apply()
    }
}
