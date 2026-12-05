package com.example.askfaculty.data.model

data class Query(
    val queryId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val institution: String = "",
    val facultyUid: String = "",
    val facultyName: String = "",
    val courseCode: String = "", // "CSE 202", "CSE 226", "CSE 224", "CSE 440", "INT 411", "MTH 401", "BTY 411"
    val subject: String = "",
    val title: String = "",
    val description: String = "",
    val status: String = "pending", // "pending", "in_progress", "resolved"
    val response: String = "",
    val responseTimestamp: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
