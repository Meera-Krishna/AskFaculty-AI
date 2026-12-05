package com.example.askfaculty.utils

object Constants {
    val INSTITUTIONS = listOf(
        "Lovely Professional University",
        "Vellore Institute of Technology (VIT)",
        "Chandigarh University",
        "Amity University",
        "Chitkara University",
        "Thapar Institute of Engineering and Technology",
        "Chandigarh Group of Colleges",
        "Panjab University",
        "University of Delhi",
        "IIT Delhi",
        "IIT Bombay",
        "NIT Jalandhar",
        "Other"
    )

    const val ROLE_STUDENT = "Student"
    const val ROLE_FACULTY = "Faculty"

    const val STATUS_PENDING = "pending"
    const val STATUS_APPROVED = "approved"

    const val QUERY_OPEN = "open"
    const val QUERY_ANSWERED = "answered"

    // Default Gemini API Key (Can be overridden dynamically or via environment)
    const val GEMINI_API_KEY = "AIzaSy_MOCK_GEMINI_API_KEY"
}
