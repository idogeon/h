package com.example.h.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 서버의 기본 URL
    private const val BASE_URL = "http://43.201.115.92:5000/"

    // Retrofit 인스턴스 생성
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create()) // JSON을 data class로 변환해주는 Gson 사용
        .build()

    // AuthService 인터페이스의 구현체를 생성
    val authService: AuthService by lazy {
        retrofit.create(AuthService::class.java)
    }
}