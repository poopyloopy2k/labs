package com.shvarsman.lab6task4

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.lab6task4.ui.theme.Lab6task4Theme

// 1. Модель данных
data class Automobile(val id: Int, val make: String, val serialNumber: String, val year: Int)

// 2. Помощник для работы с базой данных (SQLite)
class DBHelper(context: Context) : SQLiteOpenHelper(context, "AutoDB", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        Log.d("myLogs", "--- onCreate database ---")
        // Создаем таблицу согласно варианту 7.4
        db.execSQL("CREATE TABLE automobile (id INTEGER PRIMARY KEY AUTOINCREMENT, make TEXT, serial TEXT, year INTEGER);")
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        db.execSQL("DROP TABLE IF EXISTS automobile;")
        onCreate(db)
    }
}

// 3. ViewModel для управления состоянием и логикой
class AutoViewModel(val dbHelper: DBHelper) : ViewModel() {
    private val LOG_TAG = "myLogs"

    // Метод для сброса БД и добавления 5 записей
    fun resetAndSeedDatabase() {
        val db = dbHelper.writableDatabase
        db.execSQL("DELETE FROM automobile;") // Удаляем все записи
        Log.d(LOG_TAG, "Database cleared")

        // Используем Triple вместо вложенных Pair
        val cars = listOf(
            Triple("Toyota", "SN001", 2020),
            Triple("BMW", "SN002", 2021),
            Triple("Mercedes", "SN003", 2019),
            Triple("Audi", "SN004", 2022),
            Triple("Honda", "SN005", 2018)
        )

        // Теперь деструктуризация (val (make, serial, year)) работает корректно
        cars.forEach { (make, serial, year) ->
            db.execSQL("INSERT INTO automobile (make, serial, year) VALUES ('$make', '$serial', $year);")
        }
        Log.d(LOG_TAG, "5 records inserted")
    }

    fun addAutomobile(make: String, serial: String, year: Int) {
        val db = dbHelper.writableDatabase
        // Raw query для вставки
        db.execSQL("INSERT INTO automobile (make, serial, year) VALUES ('$make', '$serial', $year);")
        Log.d(LOG_TAG, "Added: $make")
    }

    fun updateAutomobile(id: Int, make: String, serial: String, year: Int) {
        val db = dbHelper.writableDatabase
        // Raw query для обновления
        db.execSQL("UPDATE automobile SET make='$make', serial='$serial', year=$year WHERE id=$id;")
        Log.d(LOG_TAG, "Updated ID: $id")
    }
}

// 4. Основная Activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dbHelper = DBHelper(this)

        setContent {
            Lab6task4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val viewModel: AutoViewModel = viewModel(
                        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return AutoViewModel(dbHelper) as T
                            }
                        }
                    )

                    // При запуске выполняем требование: удалить все и добавить 5 записей
                    // Используем LaunchedEffect, чтобы выполнить один раз при старте
                    LaunchedEffect(Unit) {
                        viewModel.resetAndSeedDatabase()
                    }

                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel,
                        context = this
                    )
                }
            }
        }
    }
}

// 5. UI на Jetpack Compose (Главный экран)
@Composable
fun MainScreen(
    modifier: Modifier,
    viewModel: AutoViewModel,
    context: Context
) {
    var make by remember { mutableStateOf("") }
    var serial by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var updateId by remember { mutableStateOf("1") } // По умолчанию обновляем запись с ID 1

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Управление Автомобилем", style = MaterialTheme.typography.headlineMedium)

        // Поля ввода для добавления/обновления
        OutlinedTextField(
            value = make,
            onValueChange = { make = it },
            label = { Text("Марка") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = serial,
            onValueChange = { serial = it },
            label = { Text("Серийный номер") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = year,
            onValueChange = { year = it },
            label = { Text("Год выпуска") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Divider()
        Text("Для обновления укажите ID:", style = MaterialTheme.typography.labelMedium)
        OutlinedTextField(
            value = updateId,
            onValueChange = { updateId = it },
            label = { Text("ID записи") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Три кнопки согласно заданию
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Кнопка 1: Открыть новую Activity со списком
            Button(
                onClick = {
                    val intent = Intent(context, DisplayActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier.weight(1f)
            ) { Text("Список (Activity 2)") }

            // Кнопка 2: Внести еще одну запись
            Button(
                onClick = {
                    if (make.isNotBlank() && serial.isNotBlank() && year.isNotBlank()) {
                        viewModel.addAutomobile(make, serial, year.toIntOrNull() ?: 2023)
                        make = ""; serial = ""; year = ""
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Добавить") }

            // Кнопка 3: Заменить данные в записи
            Button(
                onClick = {
                    if (make.isNotBlank() && serial.isNotBlank() && year.isNotBlank()) {
                        val id = updateId.toIntOrNull() ?: 1
                        viewModel.updateAutomobile(id, make, serial, year.toIntOrNull() ?: 2023)
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Обновить") }
        }
    }
}