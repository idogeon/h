package com.example.h.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.h.data.SignUpRequest
import com.example.h.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// 회원가입 UI 상태
sealed class SignUpUiState {
    object Loading : SignUpUiState()
    object Success : SignUpUiState()
    data class Error(val message: String) : SignUpUiState()
    object Empty : SignUpUiState()
}

class SignUpViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _signUpUiState = MutableStateFlow<SignUpUiState>(SignUpUiState.Empty)
    val signUpUiState: StateFlow<SignUpUiState> = _signUpUiState

    fun signUp(request: SignUpRequest) {
        viewModelScope.launch {
            _signUpUiState.value = SignUpUiState.Loading
            try {
                authRepository.signUp(request)
                _signUpUiState.value = SignUpUiState.Success
            } catch (e: Exception) {
                // 실제 앱에서는 서버의 에러 메시지를 파싱하여 보여주는 것이 더 좋습니다.
                _signUpUiState.value = SignUpUiState.Error("회원가입 중 오류가 발생했습니다.")
            }
        }
    }
}