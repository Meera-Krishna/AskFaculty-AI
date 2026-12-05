package com.example.askfaculty.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.askfaculty.data.model.Quiz
import com.example.askfaculty.data.repository.QuizRepository
import com.example.askfaculty.data.repository.UserRepository
import com.example.askfaculty.utils.ResultState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizViewModel : ViewModel() {

    val currentQuiz: StateFlow<Quiz?> = QuizRepository.currentQuiz

    private val _quizState = MutableStateFlow<ResultState<Quiz>>(ResultState.Idle)
    val quizState: StateFlow<ResultState<Quiz>> = _quizState.asStateFlow()

    fun generateQuiz(subject: String, topic: String, difficulty: String, numQuestions: Int) {
        val user = UserRepository.getCurrentUser()
        val uid = user?.uid ?: "guest_student"

        viewModelScope.launch {
            _quizState.value = ResultState.Loading
            val result = QuizRepository.generateQuiz(
                subject = subject,
                topic = topic,
                difficulty = difficulty,
                numQuestions = numQuestions,
                studentUid = uid
            )
            result.fold(
                onSuccess = { quiz ->
                    _quizState.value = ResultState.Success(quiz)
                },
                onFailure = { error ->
                    _quizState.value = ResultState.Error(error.localizedMessage ?: "Failed to generate quiz.")
                }
            )
        }
    }

    fun submitQuizScore(quizId: String, score: Int) {
        QuizRepository.submitQuizScore(quizId, score)
    }

    fun resetQuizState() {
        _quizState.value = ResultState.Idle
    }
}
