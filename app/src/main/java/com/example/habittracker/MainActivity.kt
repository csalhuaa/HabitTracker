package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.model.Habit
import com.example.habittracker.ui.HabitViewModel
import com.example.habittracker.ui.HabitFilter
import java.time.LocalDate
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.habittracker.navigation.Screen
import com.example.habittracker.ui.DetailScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController() // El controlador de navegación

                NavHost(
                    navController = navController,
                    startDestination = Screen.Main.route
                ) {
                    composable(Screen.Main.route) {
                        HabitTrackerApp(
                            onNavigateToDetail = { id ->
                                navController.navigate(Screen.Detail.createRoute(id))
                            }
                        )
                    }

                    composable(
                        route = Screen.Detail.route,
                        arguments = listOf(navArgument("habitId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val habitId = backStackEntry.arguments?.getInt("habitId")
                        DetailScreen(habitId = habitId)
                    }
                }
            }
        }
    }
}

@Composable
fun TituloApp() {
    Text(
        text = "Habit Tracker",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun HabitTrackerApp(
    viewModel: HabitViewModel = viewModel(),
    onNavigateToDetail: (Int) -> Unit
) {
    val habits by viewModel.filteredHabits.collectAsState()
    val allActiveHabits by viewModel.habitsForSelectedDate.collectAsState(emptyList())
    val completedIds by viewModel.completedIds.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val currentFilter by viewModel.filter.collectAsState()

    var input by remember { mutableStateOf("") }

    // Progreso basado en hábitos existentes en la fecha seleccionada
    val progress = if (allActiveHabits.isNotEmpty()) {
        val completedInDate = completedIds.count { id -> allActiveHabits.any { it.id == id } }
        completedInDate.toFloat() / allActiveHabits.size
    } else 0f

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TituloApp()

        // 1. Selector de Fecha
        DateSelector(selectedDate) { days -> viewModel.changeDate(days) }

        // 2. Barra de Filtros (NUEVO - MEJORA 4)
        FilterBar(currentFilter) { filter -> viewModel.setFilter(filter) }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Progreso
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text(text = "Progreso del día: ${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)

        // 4. Input
        HabitInput(input, onValueChange = { input = it }) {
            if (input.isNotBlank()) {
                viewModel.addHabit(input)
                input = ""
            }
        }

        // 5. Lista con Filtros Aplicados
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(habits, key = { it.id }) { habit ->
                val isDone = completedIds.contains(habit.id)
                val streak by viewModel.getStreakForHabit(habit.id).collectAsState(initial = 0)
                val isFutureDate = selectedDate.isAfter(LocalDate.now())

                HabitItem(
                    habit = habit,
                    isCompleted = isDone,
                    streak = streak,
                    enabled = !isFutureDate,
                    onToggle = { viewModel.toggleHabitCompletion(habit.id, it) },
                    onDelete = { viewModel.deleteHabit(habit) },
                    onClick = { onNavigateToDetail(habit.id) }
                )
            }
        }
    }
}

@Composable
fun DateSelector(selectedDate: LocalDate, onDateChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onDateChange(-1) }) { Text("<") }
        Text(
            text = if (selectedDate == LocalDate.now()) "Hoy (${selectedDate})" else selectedDate.toString(),
            style = MaterialTheme.typography.titleMedium
        )
        IconButton(onClick = { onDateChange(1) }) { Text(">") }
    }
}

@Composable
fun FilterBar(currentFilter: HabitFilter, onFilterChange: (HabitFilter) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HabitFilter.entries.forEach { filterOption ->
            FilterChip(
                selected = currentFilter == filterOption,
                onClick = { onFilterChange(filterOption) },
                label = {
                    Text(when(filterOption) {
                        HabitFilter.ALL -> "Todos"
                        HabitFilter.COMPLETED -> "Hechos"
                        HabitFilter.PENDING -> "Pendientes"
                    })
                }
            )
        }
    }
}

@Composable
fun HabitInput(value: String, onValueChange: (String) -> Unit, onAdd: () -> Unit) {
    Row(modifier = Modifier.padding(vertical = 16.dp)) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Nuevo hábito") }
        )
        Button(onClick = onAdd, modifier = Modifier.padding(start = 8.dp)) {
            Text("Agregar")
        }
    }
}

@Composable
fun HabitItem(
    habit: Habit,
    isCompleted: Boolean,
    streak: Int,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val backgroundColor = if (isCompleted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = if (isCompleted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCompleted) 0.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = onToggle,
                enabled = enabled
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (isCompleted)
                        androidx.compose.ui.text.style.TextDecoration.LineThrough
                    else null
                )

                if (streak > 0) {
                    Text(
                        text = "🔥 Racha: $streak ${if (streak == 1) "día" else "días"}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Text("🗑️")
            }
        }
    }
}