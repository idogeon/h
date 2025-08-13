package com.example.h.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.h.data.DateItem
import com.example.h.data.RoutineItem
import com.example.h.repository.RoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// HomeFragment의 UI 상태를 나타내는 데이터 클래스
data class HomeUiState(
    val greetingMessage: String = "",
    val dateList: List<DateItem> = emptyList(),
    val selectedDateText: String = "",
    val selectedFullDate: Date = Date(),
    val routineList: List<RoutineItem> = emptyList()
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val routineRepository = RoutineRepository(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        val nickname = getNicknameFromPrefs()
        val dateList = generateDateList()
        _uiState.value = _uiState.value.copy(
            greetingMessage = "안녕하세요, ${nickname}님!",
            dateList = dateList
        )
        selectDate(Date()) // 오늘 날짜로 초기 선택
    }

    fun selectDate(date: Date) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
            val dayKorean = SimpleDateFormat("EEEE", Locale.KOREAN).format(date)
            val dayOfMonth = SimpleDateFormat("dd", Locale.getDefault()).format(date)

            val routines = routineRepository.loadRoutinesForDate(dateStr)

            _uiState.value = _uiState.value.copy(
                selectedDateText = "${dayOfMonth}일 (${dayKorean})",
                selectedFullDate = date,
                routineList = routines
            )
        }
    }

    fun deleteRoutine(routineToDelete: RoutineItem) {
        viewModelScope.launch {
            val currentState = _uiState.value
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currentState.selectedFullDate)

            // 현재 리스트를 가져와서 삭제할 아이템을 제거
            val currentRoutines = routineRepository.loadRoutinesForDate(dateStr).toMutableList()
            currentRoutines.removeAll { it.name == routineToDelete.name }

            // 변경된 리스트를 저장
            routineRepository.saveRoutinesForDate(dateStr, currentRoutines)

            // UI State 업데이트
            _uiState.value = currentState.copy(routineList = currentRoutines)
        }
    }

    private fun getNicknameFromPrefs(): String {
        val prefs = getApplication<Application>().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        return prefs.getString("nickname", "사용자")?.trim()?.takeUnless { it.isEmpty() } ?: "사용자"
    }

    private fun generateDateList(): List<DateItem> {
        val dateList = mutableListOf<DateItem>()
        val sdfDay = SimpleDateFormat("E", Locale.ENGLISH)
        val sdfDate = SimpleDateFormat("dd", Locale.ENGLISH)
        val calendar = Calendar.getInstance()

        for (i in 0 until 7) {
            val fullDate = calendar.time
            val day = sdfDay.format(fullDate).uppercase(Locale.ENGLISH)
            val date = sdfDate.format(fullDate)
            dateList.add(DateItem(day = day, date = date, fullDate = fullDate))
            calendar.add(Calendar.DATE, 1)
        }
        return dateList
    }
}