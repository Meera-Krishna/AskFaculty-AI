package com.example.askfaculty.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.askfaculty.data.model.User
import com.example.askfaculty.data.repository.AuthRepository
import com.example.askfaculty.data.repository.UserRepository
import com.example.askfaculty.utils.ResultState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<ResultState<User>>(ResultState.Idle)
    val authState: StateFlow<ResultState<User>> = _authState.asStateFlow()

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
        designation: String = ""
    ) {
        viewModelScope.launch {
            _authState.value = ResultState.Loading
            AuthRepository.register(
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
                designation = designation
            ) { result ->
                result.fold(
                    onSuccess = { uid ->
                        val user = User(
                            uid = uid,
                            fullName = fullName,
                            email = email,
                            phone = phone,
                            institution = institution,
                            idNumber = idNumber,
                            department = department,
                            role = role,
                            course = course,
                            year = year,
                            semester = semester,
                            designation = designation,
                            verificationStatus = "approved"
                        )
                        UserRepository.setCurrentUser(user)
                        _authState.value = ResultState.Success(user)
                    },
                    onFailure = { error ->
                        _authState.value = ResultState.Error(error.localizedMessage ?: "Registration failed.")
                    }
                )
            }
        }
    }

    fun login(institution: String, idNumber: String, password: String, role: String) {
        viewModelScope.launch {
            _authState.value = ResultState.Loading
            AuthRepository.login(institution, idNumber, password, role) { result ->
                result.fold(
                    onSuccess = { user ->
                        UserRepository.setCurrentUser(user)
                        _authState.value = ResultState.Success(user)
                    },
                    onFailure = { error ->
                        _authState.value = ResultState.Error(error.localizedMessage ?: "Login failed.")
                    }
                )
            }
        }
    }

    fun logout() {
        AuthRepository.logout()
        UserRepository.clearCurrentUser()
        _authState.value = ResultState.Idle
    }

    fun resetState() {
        _authState.value = ResultState.Idle
    }
}
