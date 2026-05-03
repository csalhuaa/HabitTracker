package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HabitTrackerApp()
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
fun HabitItem(
    habit: Habit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = habit.isCompletedToday,
                onCheckedChange = onToggle
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = habit.title,
                style = if (habit.isCompletedToday)
                    MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                else
                    MaterialTheme.typography.bodyLarge
            )
        }
        Button(onClick = onDelete) {
            Text("Eliminar")
        }
    }
}

// ... (mismos imports agregando Icon e Icons)
@Composable
fun HabitTrackerApp(viewModel: HabitViewModel = viewModel()) {
    val habits by viewModel.allHabits.collectAsState()
    val completedIds by viewModel.completedIds.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    var input by remember { mutableStateOf("") }

    val progress = if (habits.isNotEmpty()) completedIds.size.toFloat() / habits.size else 0f

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TituloApp()

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.changeDate(-1) }) { Text("<") }
            Text(
                text = if (selectedDate == LocalDate.now()) "Hoy (${selectedDate})" else selectedDate.toString(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            IconButton(onClick = { viewModel.changeDate(1) }) { Text(">") }
        }

        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text("Progreso del día: ${(progress * 100).toInt()}%")

        // Input de nuevos hábitos
        Row(modifier = Modifier.padding(vertical = 16.dp)) {
            TextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Nuevo hábito") })
            Button(onClick = { if (input.isNotBlank()) { viewModel.addHabit(input); input = "" } }, modifier = Modifier.padding(start = 8.dp)) {
                Text("Agregar")
            }
        }

        LazyColumn {
            items(habits, key = { it.id }) { habit ->
                val isDone = completedIds.contains(habit.id)
                HabitItem(
                    habit = habit,
                    isCompleted = isDone,
                    onToggle = { viewModel.toggleHabitCompletion(habit.id, it) },
                    onDelete = { viewModel.deleteHabit(habit) }
                )
            }
        }
    }
}

@Composable
fun HabitItem(habit: Habit, isCompleted: Boolean, onToggle: (Boolean) -> Unit, onDelete: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = isCompleted, onCheckedChange = onToggle)
        Text(text = habit.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onDelete) { Text("Eliminar") }
    }
}