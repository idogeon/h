package com.example.h.data

import com.google.gson.annotations.SerializedName

// 서버에 로그인을 요청할 때 보낼 데이터 모델
data class LoginRequest(
    val email: String,
    val password: String
)

// 로그인 성공 시 서버로부터 받을 데이터 모델
data class LoginResponse(
    @SerializedName("access_token") // JSON의 키 이름과 변수 이름이 다를 때 사용
    val accessToken: String,
    val nickname: String,
    @SerializedName("user_id")
    val userId: Int
)

// 회원가입 요청 데이터 모델
data class SignUpRequest(
    val email: String,
    val password: String,
    val username: String,
    val birth_date: String,
    val nickname: String
)

// 회원가입 응답 데이터 모델 (성공 메시지만 받음)
data class SignUpResponse(
    val message: String
)