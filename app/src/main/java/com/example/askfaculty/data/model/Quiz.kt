package com.example.askfaculty.data.model

data class Question(
    val id: Int = 0,
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0,
    val explanation: String = ""
)

data class Quiz(
    val quizId: String = "",
    val studentUid: String = "",
    val subject: String = "",
    val topic: String = "",
    val difficulty: String = "Medium", // "Easy", "Medium", "Hard"
    val questions: List<Question> = emptyList(),
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
