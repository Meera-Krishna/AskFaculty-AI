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

class StudentViewModel : ViewModel() {

    private val _submitState = MutableStateFlow<ResultState<String>>(ResultState.Idle)
    val submitState: StateFlow<ResultState<String>> = _submitState.asStateFlow()

    private val _studentQueries = MutableStateFlow<List<Query>>(emptyList())
    val studentQueries: StateFlow<List<Query>> = _studentQueries.asStateFlow()

    init {
        loadQueries()
    }

    fun loadQueries() {
        val currentUser = UserRepository.getCurrentUser() ?: return
        viewModelScope.launch {
            QueryRepository.getStudentQueriesFlow(currentUser.uid).collect { list ->
                _studentQueries.value = list
            }
        }
    }

    fun submitQuery(
        courseCode: String,
        subject: String,
        facultyUid: String,
        facultyName: String,
        title: String,
        description: String
    ) {
        val user = UserRepository.getCurrentUser() ?: return
        viewModelScope.launch {
            _submitState.value = ResultState.Loading
            val query = Query(
                studentUid = user.uid.ifBlank { "STU_2026_8891" },
                studentName = user.fullName.ifBlank { "Student" },
                institution = user.institution.ifBlank { "Lovely Professional University" },
                facultyUid = facultyUid,
                facultyName = facultyName,
                courseCode = courseCode,
                subject = subject,
                title = title,
                description = description,
                status = "pending"
            )
            QueryRepository.submitQuery(query) { result ->
                result.fold(
                    onSuccess = { queryId ->
                        _submitState.value = ResultState.Success(queryId)
                    },
                    onFailure = { error ->
                        _submitState.value = ResultState.Error(error.localizedMessage ?: "Failed to submit query.")
                    }
                )
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = ResultState.Idle
    }
}
