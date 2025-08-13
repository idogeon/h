package com.example.h.repository

import com.example.h.api.RetrofitClient
import com.example.h.data.LoginRequest
import com.example.h.data.LoginResponse
import com.example.h.data.SignUpRequest
import com.example.h.data.SignUpResponse



class AuthRepository {
    // AuthService를 통해 로그인 API를 호출하는 함수
    suspend fun login(email: String, password: String): LoginResponse {
        val request = LoginRequest(email, password)
        return RetrofitClient.authService.login(request)
    }
    suspend fun signUp(request: SignUpRequest): SignUpResponse {
        return RetrofitClient.authService.signUp(request)
    }
}