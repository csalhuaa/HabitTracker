package com.example.habittracker.data

import androidx.room.*
import com.example.habittracker.model.Habit
import com.example.habittracker.model.HabitRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits")
    fun getAllHabits(): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markCompleted(record: HabitRecord)

    @Query("DELETE FROM habit_records WHERE habitId = :habitId AND date = :date")
    suspend fun unmarkCompleted(habitId: Int, date: String)

    @Query("SELECT habitId FROM habit_records WHERE date = :date")
    fun getCompletedHabitIdsForDate(date: String): Flow<List<Int>>

    @Query("SELECT date FROM habit_records WHERE habitId = :habitId ORDER BY date DESC")
    fun getCompletionDatesForHabit(habitId: Int): Flow<List<String>>

    @Query("SELECT * FROM habits WHERE id = :id")
    fun getHabitById(id: Int): Flow<Habit>
}