package com.example.askfaculty.data.repository

import com.example.askfaculty.data.ai.GeminiAIService
import com.example.askfaculty.data.model.Quiz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object QuizRepository {

    private val _currentQuiz = MutableStateFlow<Quiz?>(null)
    val currentQuiz: StateFlow<Quiz?> = _currentQuiz.asStateFlow()

    private val quizHistory = mutableListOf<Quiz>()

    suspend fun generateQuiz(
        subject: String,
        topic: String,
        difficulty: String,
        numQuestions: Int,
        studentUid: String
    ): Result<Quiz> {
        val result = GeminiAIService.generateQuiz(subject, topic, difficulty, numQuestions)
        return result.map { questions ->
            val quiz = Quiz(
                quizId = "quiz_${System.currentTimeMillis()}",
                studentUid = studentUid,
                subject = subject,
                topic = topic,
                difficulty = difficulty,
                questions = questions,
                totalQuestions = questions.size
            )
            _currentQuiz.value = quiz
            quiz
        }
    }

    fun submitQuizScore(quizId: String, score: Int) {
        val quiz = _currentQuiz.value
        if (quiz != null && quiz.quizId == quizId) {
            val updated = quiz.copy(score = score)
            _currentQuiz.value = updated
            quizHistory.removeAll { it.quizId == quizId }
            quizHistory.add(updated)
        }
    }

    fun getQuizHistory(): List<Quiz> = quizHistory.toList()
}
