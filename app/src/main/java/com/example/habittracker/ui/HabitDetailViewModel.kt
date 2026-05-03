package com.example.habittracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.HabitDatabase
import com.example.habittracker.model.Habit
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HabitDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val dao = HabitDatabase.getDatabase(application).habitDao()

    val habitId: Int = checkNotNull(savedStateHandle["habitId"])

    val habit: StateFlow<Habit?> = dao.getHabitById(habitId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}