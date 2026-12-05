package com.example.askfaculty.data.model

data class User(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val institution: String = "",
    val idNumber: String = "",
    val department: String = "",
    val role: String = "", // "Student" or "Faculty"
    val course: String = "",
    val year: String = "",
    val semester: String = "",
    val designation: String = "",
    val verificationStatus: String = "approved", // "approved" for student, "pending" for faculty
    val profileImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
