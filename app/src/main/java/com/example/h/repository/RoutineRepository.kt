package com.example.h.repository

import android.content.Context
import com.example.h.data.RoutineItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class RoutineRepository(context: Context) {

    private val prefs = context.getSharedPreferences("RoutinePrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // 특정 날짜의 루틴 목록 불러오기
    fun loadRoutinesForDate(date: String): List<RoutineItem> {
        val json = prefs.getString("routine_$date", null)
        return if (json != null) {
            val type = object : TypeToken<List<RoutineItem>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    // 특정 날짜의 루틴 목록 저장하기
    fun saveRoutinesForDate(date: String, routines: List<RoutineItem>) {
        val json = gson.toJson(routines)
        prefs.edit().putString("routine_$date", json).apply()
    }
}