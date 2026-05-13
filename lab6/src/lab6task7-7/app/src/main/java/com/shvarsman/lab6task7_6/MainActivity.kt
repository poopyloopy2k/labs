package com.shvarsman.lab6task7_6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.lab6task7_6.ui.theme.Lab6task76Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            Lab6task76Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    App(
                        modifier = Modifier.padding(innerPadding),
                        vm = vm
                    )
                }
            }
        }
    }
}

@Composable
fun App(modifier: Modifier, vm: MainViewModel) {
    val list by vm.list.collectAsState()
    val statsList by vm.statsList.collectAsState()
    val totalSum by vm.totalSum.collectAsState()

    var filterText by remember { mutableStateOf("") }
    var isGrouped by remember { mutableStateOf(false) }

    Column(modifier = modifier.padding(16.dp)) {

        // Блок агрегации
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text("Всего часов в БД: ${totalSum}", style = MaterialTheme.typography.titleMedium)
            }
        }

        // Кнопки управления
        Row {
            Button(onClick = {
                isGrouped = false
                vm.loadAll()
            }) {
                Text("Все")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                isGrouped = true
                vm.loadGrouped()
            }) {
                Text("Группировка")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Button(onClick = vm::sortByName) {
                Text("Сорт. по имени")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = vm::sortByLecture) {
                Text("Сорт. по лекциям")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Фильтр
        Row {
            OutlinedTextField(
                value = filterText,
                onValueChange = { filterText = it },
                label = { Text("Мин часы") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                val value = filterText.toIntOrNull() ?: 0
                isGrouped = false
                vm.filter(value)
            }) {
                Text("Фильтр")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Список
        LazyColumn {
            if (isGrouped) {
                items(statsList) { stats ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(text = "Преподаватель: ${stats.name}", style = MaterialTheme.typography.titleSmall)
                            Text(text = "Всего часов: ${stats.totalHours}")
                            Text(text = "Дисциплин: ${stats.disciplinesCount}")
                        }
                    }
                }
            } else {
                items(list) { item ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("${item.name}: ${item.discipline_name}")
                            Text("Лек ${item.lecture_hours}, Лаб ${item.lab_hours}, Всего ${item.total}")
                        }
                    }
                }
            }
        }
    }
}