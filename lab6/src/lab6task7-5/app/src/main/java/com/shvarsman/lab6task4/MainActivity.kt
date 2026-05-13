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

// 1. Модель данных (Схема задания 7.5)
data class Automobile(
    val id: Int,
    val make: String,           // Марка
    val serialNumber: String,   // Серийный номер
    val year: Int,              // Год выпуска
    val color: String,          // Цвет (новое поле)
    val inspectionYear: Int,    // Год техосмотра (новое поле)
    val price: Int              // Цена (новое поле)
)

// 2. Помощник для работы с базой данных (SQLite)
class DBHelper(context: Context) : SQLiteOpenHelper(context, "AutoDB", null, 2) {
    // Версия БД = 2 для поддержки миграции в задании 7.5

    override fun onCreate(db: SQLiteDatabase) {
        Log.d("myLogs", "--- onCreate database ---")
        // Создаем таблицу сразу с полным набором полей для новых установок
        db.execSQL("""
            CREATE TABLE automobile (
                id INTEGER PRIMARY KEY AUTOINCREMENT, 
                make TEXT, 
                serial TEXT, 
                year INTEGER,
                color TEXT,
                inspectionYear INTEGER,
                price INTEGER
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d("myLogs", "--- onUpgrade database: $oldVersion -> $newVersion ---")
        // Миграция данных с использованием ALTER TABLE для сохранения записей
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE automobile ADD COLUMN color TEXT DEFAULT 'White';")
                db.execSQL("ALTER TABLE automobile ADD COLUMN inspectionYear INTEGER DEFAULT 0;")
                db.execSQL("ALTER TABLE automobile ADD COLUMN price INTEGER DEFAULT 0;")
                Log.d("myLogs", "Columns added successfully via ALTER TABLE")
            } catch (e: Exception) {
                Log.e("myLogs", "Error updating schema: ${e.message}")
            }
        }
    }
}

// 3. ViewModel для управления состоянием и логикой
class AutoViewModel(val dbHelper: DBHelper) : ViewModel() {
    private val LOG_TAG = "myLogs"
    val automobileList = mutableStateListOf<Automobile>()

    // Метод для сброса БД и добавления 5 записей (требование задания при запуске)
    fun resetAndSeedDatabase() {
        val db = dbHelper.writableDatabase
        db.execSQL("DELETE FROM automobile;")
        Log.d(LOG_TAG, "Database cleared")

        // Используем Triple для удобной передачи 3-х основных параметров
        val cars = listOf(
            Triple("Toyota", "SN001", 2020),
            Triple("BMW", "SN002", 2021),
            Triple("Mercedes", "SN003", 2019),
            Triple("Audi", "SN004", 2022),
            Triple("Honda", "SN005", 2018)
        )

        cars.forEach { (make, serial, year) ->
            // Вставка с новыми полями через raw query (execSQL)
            db.execSQL("""
                INSERT INTO automobile (make, serial, year, color, inspectionYear, price) 
                VALUES ('$make', '$serial', $year, 'Silver', ${year + 1}, ${10000 * (2023 - year)})
            """)
        }
        readAutomobiles()
        Log.d(LOG_TAG, "5 records inserted")
    }

    fun readAutomobiles() {
        automobileList.clear()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM automobile", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val make = cursor.getString(cursor.getColumnIndexOrThrow("make"))
                val serial = cursor.getString(cursor.getColumnIndexOrThrow("serial"))
                val year = cursor.getInt(cursor.getColumnIndexOrThrow("year"))
                val color = cursor.getString(cursor.getColumnIndexOrThrow("color"))
                val inspectionYear = cursor.getInt(cursor.getColumnIndexOrThrow("inspectionYear"))
                val price = cursor.getInt(cursor.getColumnIndexOrThrow("price"))

                automobileList.add(Automobile(id, make, serial, year, color, inspectionYear, price))
            } while (cursor.moveToNext())
        }
        cursor.close()
    }

    fun addAutomobile(make: String, serial: String, year: Int, color: String, inspectionYear: Int, price: Int) {
        val db = dbHelper.writableDatabase
        db.execSQL("""
            INSERT INTO automobile (make, serial, year, color, inspectionYear, price) 
            VALUES ('$make', '$serial', $year, '$color', $inspectionYear, $price)
        """)
        readAutomobiles()
        Log.d(LOG_TAG, "Added: $make")
    }

    fun updateAutomobile(id: Int, make: String, serial: String, year: Int, color: String, inspectionYear: Int, price: Int) {
        val db = dbHelper.writableDatabase
        db.execSQL("""
            UPDATE automobile 
            SET make='$make', serial='$serial', year=$year, color='$color', inspectionYear=$inspectionYear, price=$price 
            WHERE id=$id
        """)
        readAutomobiles()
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
    var color by remember { mutableStateOf("") }
    var inspectionYear by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var updateId by remember { mutableStateOf("1") }

    Column(
        modifier = modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Автомобили (v2)", style = MaterialTheme.typography.headlineMedium)

        // Поля ввода
        OutlinedTextField(value = make, onValueChange = { make = it }, label = { Text("Марка") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = serial, onValueChange = { serial = it }, label = { Text("Серийный номер") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Год выпуска") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = color, onValueChange = { color = it }, label = { Text("Цвет") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = inspectionYear, onValueChange = { inspectionYear = it }, label = { Text("Год техосмотра") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Цена") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        OutlinedTextField(value = updateId, onValueChange = { updateId = it }, label = { Text("ID для обновления") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        // Три кнопки согласно заданию
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Кнопка 1: Открыть новую Activity со списком
            Button(onClick = {
                val intent = Intent(context, DisplayActivity::class.java)
                context.startActivity(intent)
            }, modifier = Modifier.weight(1f)) { Text("Список") }

            // Кнопка 2: Внести еще одну запись
            Button(onClick = {
                if (make.isNotBlank() && year.isNotBlank()) {
                    viewModel.addAutomobile(
                        make, serial, year.toIntOrNull() ?: 2023,
                        color.ifBlank { "White" },
                        inspectionYear.toIntOrNull() ?: 2023,
                        price.toIntOrNull() ?: 0
                    )
                    make = ""; serial = ""; year = ""; color = ""; inspectionYear = ""; price = ""
                }
            }, modifier = Modifier.weight(1f)) { Text("Добавить") }

            // Кнопка 3: Заменить данные в записи
            Button(onClick = {
                if (make.isNotBlank() && year.isNotBlank()) {
                    viewModel.updateAutomobile(
                        updateId.toIntOrNull() ?: 1, make, serial, year.toIntOrNull() ?: 2023,
                        color.ifBlank { "White" },
                        inspectionYear.toIntOrNull() ?: 2023,
                        price.toIntOrNull() ?: 0
                    )
                }
            }, modifier = Modifier.weight(1f)) { Text("Обновить") }
        }

        Button(onClick = { viewModel.readAutomobiles() }, modifier = Modifier.fillMaxWidth()) {
            Text("Обновить список на экране")
        }
    }
}