package com.example.habittracker.navigation

sealed class Screen(val route: String) {
    object Main : Screen("main_screen")
    object Detail : Screen("detail_screen/{habitId}") {
        fun createRoute(habitId: Int) = "detail_screen/$habitId"
    }
}