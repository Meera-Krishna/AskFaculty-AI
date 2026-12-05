package com.example.askfaculty.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.askfaculty.data.model.Message
import com.example.askfaculty.data.repository.ChatRepository
import com.example.askfaculty.utils.ResultState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    val messages: StateFlow<List<Message>> = ChatRepository.messages

    private val _chatState = MutableStateFlow<ResultState<Unit>>(ResultState.Idle)
    val chatState: StateFlow<ResultState<Unit>> = _chatState.asStateFlow()

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _chatState.value = ResultState.Loading
            val result = ChatRepository.sendMessage(prompt)
            result.fold(
                onSuccess = {
                    _chatState.value = ResultState.Success(Unit)
                },
                onFailure = { error ->
                    _chatState.value = ResultState.Error(error.localizedMessage ?: "Failed to get AI response.")
                }
            )
        }
    }

    fun clearChat() {
        ChatRepository.clearHistory()
        _chatState.value = ResultState.Idle
    }
}
