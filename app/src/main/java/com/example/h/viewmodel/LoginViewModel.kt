package com.example.h.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.h.data.LoginResponse
import com.example.h.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// 로그인 UI 상태를 나타내는 Sealed Class (성공, 실패, 로딩 중 등)
sealed class LoginUiState {
    object Loading : LoginUiState() // 로딩
    data class Success(val loginResponse: LoginResponse) : LoginUiState() // 성공
    data class Error(val message: String) : LoginUiState() // 실패
    object Empty : LoginUiState() // 초기 상태
}

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    // UI에 노출할 로그인 상태 (StateFlow 사용)
    private val _loginUiState = MutableStateFlow<LoginUiState>(LoginUiState.Empty)
    val loginUiState: StateFlow<LoginUiState> = _loginUiState

    fun login(email: String, password: String) {
        // viewModelScope에서 코루틴 실행 (ViewModel 생명주기에 맞춰 관리됨)
        viewModelScope.launch {
            _loginUiState.value = LoginUiState.Loading // 상태를 '로딩 중'으로 변경
            try {
                val response = authRepository.login(email, password)
                _loginUiState.value = LoginUiState.Success(response) // 성공 시, 응답 데이터와 함께 '성공' 상태로 변경
            } catch (e: Exception) {
                // 실패 시, 에러 메시지와 함께 '실패' 상태로 변경
                _loginUiState.value = LoginUiState.Error("아이디 또는 비밀번호를 확인해주세요.")
            }
        }
    }
}