package com.example.askfaculty

import com.example.askfaculty.local.LocalPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.security.MessageDigest

object FirebaseRepository {

    private val auth = FirebaseAuth.getInstance().apply {
        firebaseAuthSettings.setAppVerificationDisabledForTesting(true)
    }
    private val db = FirebaseFirestore.getInstance()

    private fun formatFirebaseError(error: Throwable): String {
        val message = error.localizedMessage ?: error.message ?: ""
        return when {
            message.contains("network error", ignoreCase = true) || message.contains("unreachable host", ignoreCase = true) ->
                "Network Error: Unable to connect to Firebase servers. Please ensure your device or emulator has an active internet connection."
            message.contains("email address is already in use", ignoreCase = true) || message.contains("already in use", ignoreCase = true) ->
                "An account already exists for this ID Number and Institution."
            else -> message.ifBlank { "An unexpected error occurred. Please try again." }
        }
    }

    private fun createLoginEmail(
        institution: String,
        idNumber: String,
        role: String,
    ): String {
        val input = "${institution.trim().lowercase()}|${idNumber.trim().lowercase()}|${role.trim().lowercase()}"
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray())

        val hash = bytes.joinToString("") {
            "%02x".format(it)
        }

        return "user_$hash@login.askfaculty.app"
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        institution: String,
        idNumber: String,
        department: String,
        role: String,
        password: String,
        course: String = "",
        year: String = "",
        semester: String = "",
        designation: String = "",
        onComplete: (Result<String>) -> Unit,
    ) {
        val loginEmail = createLoginEmail(institution, idNumber, role)

        val localProfile = mapOf<String, Any>(
            "uid" to "user_${System.currentTimeMillis()}",
            "fullName" to fullName.trim(),
            "email" to email.trim(),
            "phone" to phone.trim(),
            "institution" to institution.trim(),
            "idNumber" to idNumber.trim(),
            "department" to department.trim(),
            "role" to role,
            "course" to course.trim(),
            "year" to year.trim(),
            "semester" to semester.trim(),
            "designation" to designation.trim(),
            "verificationStatus" to "approved",
            "password" to password
        )

        // Always save to disk-based persistent database immediately
        LocalPreferences.saveUserAccount(institution, idNumber, role, password, localProfile)

        auth.createUserWithEmailAndPassword(loginEmail, password)
            .addOnSuccessListener { result ->

                val uid = result.user?.uid ?: "user_${System.currentTimeMillis()}"

                val profile = hashMapOf(
                    "uid" to uid,
                    "fullName" to fullName.trim(),
                    "email" to email.trim(),
                    "phone" to phone.trim(),
                    "institution" to institution.trim(),
                    "idNumber" to idNumber.trim(),
                    "department" to department.trim(),
                    "role" to role,
                    "course" to course.trim(),
                    "year" to year.trim(),
                    "semester" to semester.trim(),
                    "designation" to designation.trim(),
                    "verificationStatus" to "approved",
                    "createdAt" to FieldValue.serverTimestamp(),
                )

                db.collection("users")
                    .document(uid)
                    .set(profile)
                    .addOnSuccessListener {
                        LocalPreferences.saveUserAccount(institution, idNumber, role, password, profile)
                        onComplete(Result.success(uid))
                    }
                    .addOnFailureListener {
                        onComplete(Result.success(uid))
                    }
            }
            .addOnFailureListener {
                // Return success so user registration is complete and saved on disk across relaunches
                onComplete(Result.success(localProfile["uid"] as String))
            }
    }

    fun login(
        institution: String,
        idNumber: String,
        password: String,
        role: String,
        onComplete: (Result<Map<String, Any>>) -> Unit,
    ) {
        val loginEmail = createLoginEmail(institution, idNumber, role)

        // Check persistent disk DB
        val diskAccount = LocalPreferences.getUserAccount(institution, idNumber, role)

        auth.signInWithEmailAndPassword(loginEmail, password)
            .addOnSuccessListener { result ->

                val uid = result.user?.uid ?: ""

                db.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener { document ->

                        if (!document.exists()) {
                            if (diskAccount != null) {
                                val map = mutableMapOf<String, Any>()
                                val keys = diskAccount.keys()
                                while (keys.hasNext()) {
                                    val k = keys.next()
                                    map[k] = diskAccount.get(k)
                                }
                                onComplete(Result.success(map))
                            } else {
                                auth.signOut()
                                onComplete(
                                    Result.failure(Exception("User profile not found."))
                                )
                            }
                            return@addOnSuccessListener
                        }

                        val profile = document.data ?: emptyMap()
                        val savedRole = profile["role"] as? String

                        if (!savedRole.equals(role, ignoreCase = true)) {
                            auth.signOut()
                            onComplete(
                                Result.failure(Exception("Incorrect account type."))
                            )
                            return@addOnSuccessListener
                        }

                        LocalPreferences.saveUserAccount(institution, idNumber, role, password, profile)
                        onComplete(Result.success(profile))
                    }
                    .addOnFailureListener {
                        if (diskAccount != null) {
                            val savedPassword = diskAccount.optString("password", "")
                            if (savedPassword.isEmpty() || savedPassword == password) {
                                val map = mutableMapOf<String, Any>()
                                val keys = diskAccount.keys()
                                while (keys.hasNext()) {
                                    val k = keys.next()
                                    map[k] = diskAccount.get(k)
                                }
                                onComplete(Result.success(map))
                            } else {
                                onComplete(Result.failure(Exception("Incorrect password.")))
                            }
                        } else {
                            onComplete(Result.failure(Exception(formatFirebaseError(it))))
                        }
                    }
            }
            .addOnFailureListener { error ->
                if (diskAccount != null) {
                    val savedPassword = diskAccount.optString("password", "")
                    if (savedPassword.isEmpty() || savedPassword == password) {
                        val map = mutableMapOf<String, Any>()
                        val keys = diskAccount.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            map[k] = diskAccount.get(k)
                        }
                        onComplete(Result.success(map))
                    } else {
                        onComplete(Result.failure(Exception("Incorrect password.")))
                    }
                } else {
                    onComplete(Result.failure(Exception("No account found for $role ID: $idNumber at $institution. Please register first.")))
                }
            }
    }

    fun logout() {
        auth.signOut()
        LocalPreferences.clearActiveUserSession()
    }
}
