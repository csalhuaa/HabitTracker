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
import java.time.temporal.ChronoUnit

enum class HabitFilter { ALL, COMPLETED, PENDING }

class HabitViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = HabitDatabase.getDatabase(application).habitDao()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    private val _filter = MutableStateFlow(HabitFilter.ALL)
    val filter: StateFlow<HabitFilter> = _filter

    val completedIds: StateFlow<List<Int>> = _selectedDate
        .flatMapLatest { date -> dao.getCompletedHabitIdsForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitsForSelectedDate: Flow<List<Habit>> = combine(
        dao.getAllHabits(),
        _selectedDate
    ) { allHabits, date ->
        allHabits.filter { !LocalDate.parse(it.createdAt).isAfter(date) }
    }

    val filteredHabits: StateFlow<List<Habit>> = combine(
        habitsForSelectedDate,
        completedIds,
        _filter
    ) { habits, completed, currentFilter ->
        when (currentFilter) {
            HabitFilter.ALL -> habits
            HabitFilter.COMPLETED -> habits.filter { completed.contains(it.id) }
            HabitFilter.PENDING -> habits.filter { !completed.contains(it.id) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(newFilter: HabitFilter) {
        _filter.value = newFilter
    }
    fun addHabit(title: String) = viewModelScope.launch {
        dao.insertHabit(Habit(title = title, createdAt = LocalDate.now().toString()))
    }

    fun changeDate(days: Int) {
        _selectedDate.value = _selectedDate.value.plusDays(days.toLong())
    }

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

    fun getStreakForHabit(habitId: Int): Flow<Int> = dao.getCompletionDatesForHabit(habitId).map { dates ->
        if (dates.isEmpty()) return@map 0

        val today = LocalDate.now()
        val localDates = dates.map { LocalDate.parse(it) }
            .filter { !it.isAfter(today) }
            .distinct()
            .sortedDescending()

        if (localDates.isEmpty()) return@map 0

        var streak = 0
        var currentDate = today

        if (localDates.first() != currentDate && localDates.first() != currentDate.minusDays(1)) {
            return@map 0
        }

        var expectedDate = localDates.first()
        for (date in localDates) {
            if (date == expectedDate) {
                streak++
                expectedDate = expectedDate.minusDays(1)
            } else {
                break
            }
        }
        streak
    }
}