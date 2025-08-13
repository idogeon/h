package com.example.h.data

import java.util.Date

data class RoutineItem(
    val name: String,
    val gifUrl: String,
    val sets: Int,
    val reps: Int,
    val weight: Int
)

data class DateItem(
    val day: String,
    val date: String,
    val fullDate: Date
)