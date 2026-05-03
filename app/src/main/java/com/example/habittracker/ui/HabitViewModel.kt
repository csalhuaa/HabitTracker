package com.example.habittracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.HabitDatabase
import com.example.habittracker.model.Habit
import com.example.habittracker.model.HabitRecord
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = HabitDatabase.getDatabase(application).habitDao()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    val allHabits: StateFlow<List<Habit>> = dao.getAllHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedIds: StateFlow<List<Int>> = _selectedDate
        .flatMapLatest { date -> dao.getCompletedHabitIdsForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun changeDate(days: Int) {
        _selectedDate.value = _selectedDate.value.plusDays(days.toLong())
    }

    fun addHabit(title: String) = viewModelScope.launch { dao.insertHabit(Habit(title = title)) }

    fun toggleHabitCompletion(habitId: Int, completed: Boolean) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value.toString()
            if (completed) {
                dao.markCompleted(HabitRecord(habitId = habitId, date = dateStr))
            } else {
                dao.unmarkCompleted(habitId, dateStr)
            }
        }
    }

    fun deleteHabit(habit: Habit) = viewModelScope.launch { dao.deleteHabit(habit) }
}