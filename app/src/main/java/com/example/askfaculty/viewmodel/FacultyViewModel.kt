package com.example.askfaculty.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.askfaculty.data.model.Query
import com.example.askfaculty.data.repository.QueryRepository
import com.example.askfaculty.data.repository.UserRepository
import com.example.askfaculty.utils.ResultState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FacultyViewModel : ViewModel() {

    private val _facultyQueries = MutableStateFlow<List<Query>>(emptyList())
    val facultyQueries: StateFlow<List<Query>> = _facultyQueries.asStateFlow()

    private val _answerState = MutableStateFlow<ResultState<Unit>>(ResultState.Idle)
    val answerState: StateFlow<ResultState<Unit>> = _answerState.asStateFlow()

    init {
        loadQueries()
    }

    fun loadQueries() {
        val user = UserRepository.getCurrentUser()
        val facultyUid = user?.uid ?: ""
        val institution = user?.institution ?: ""
        viewModelScope.launch {
            QueryRepository.getFacultyQueriesFlow(facultyUid, institution).collect { list ->
                _facultyQueries.value = list
            }
        }
    }

    fun updateQueryStatusAndAnswer(queryId: String, newStatus: String, responseText: String) {
        viewModelScope.launch {
            _answerState.value = ResultState.Loading
            QueryRepository.updateQueryStatusAndAnswer(queryId, newStatus, responseText) { result ->
                result.fold(
                    onSuccess = {
                        _answerState.value = ResultState.Success(Unit)
                    },
                    onFailure = { error ->
                        _answerState.value = ResultState.Error(error.localizedMessage ?: "Failed to update query.")
                    }
                )
            }
        }
    }

    fun answerQuery(queryId: String, responseText: String) {
        updateQueryStatusAndAnswer(queryId, "resolved", responseText)
    }

    fun resetAnswerState() {
        _answerState.value = ResultState.Idle
    }
}
