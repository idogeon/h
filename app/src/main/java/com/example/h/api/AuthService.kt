package com.example.h.api

import com.example.h.data.LoginRequest
import com.example.h.data.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST
import com.example.h.data.SignUpRequest
import com.example.h.data.SignUpResponse



interface AuthService {
    @POST("auth/login") // HTTP POST 요청, 세부 주소는 "auth/login"
    suspend fun login(
        @Body request: LoginRequest // 요청 본문에 LoginRequest 객체를 담아서 보냄
    ): LoginResponse // 성공하면 LoginResponse 객체를 반환
    @POST("auth/register") // 회원가입 API 엔드포인트
    suspend fun signUp(@Body request: SignUpRequest): SignUpResponse
}