package com.example.askfaculty.data.repository

import com.example.askfaculty.FirebaseRepository
import com.example.askfaculty.data.model.User

object AuthRepository {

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
        onComplete: (Result<String>) -> Unit
    ) {
        FirebaseRepository.register(
            fullName = fullName,
            email = email,
            phone = phone,
            institution = institution,
            idNumber = idNumber,
            department = department,
            role = role,
            password = password,
            course = course,
            year = year,
            semester = semester,
            designation = designation,
            onComplete = onComplete
        )
    }

    fun login(
        institution: String,
        idNumber: String,
        password: String,
        role: String,
        onComplete: (Result<User>) -> Unit
    ) {
        FirebaseRepository.login(
            institution = institution,
            idNumber = idNumber,
            password = password,
            role = role
        ) { result ->
            result.fold(
                onSuccess = { map ->
                    val user = User(
                        uid = map["uid"] as? String ?: "",
                        fullName = map["fullName"] as? String ?: "",
                        email = map["email"] as? String ?: "",
                        phone = map["phone"] as? String ?: "",
                        institution = map["institution"] as? String ?: "",
                        idNumber = map["idNumber"] as? String ?: "",
                        department = map["department"] as? String ?: "",
                        role = map["role"] as? String ?: role,
                        course = map["course"] as? String ?: "",
                        year = map["year"] as? String ?: "",
                        semester = map["semester"] as? String ?: "",
                        designation = map["designation"] as? String ?: "",
                        verificationStatus = map["verificationStatus"] as? String ?: "approved",
                        profileImageUrl = map["profileImageUrl"] as? String ?: ""
                    )
                    onComplete(Result.success(user))
                },
                onFailure = { error ->
                    onComplete(Result.failure(error))
                }
            )
        }
    }

    fun logout() {
        FirebaseRepository.logout()
    }
}
