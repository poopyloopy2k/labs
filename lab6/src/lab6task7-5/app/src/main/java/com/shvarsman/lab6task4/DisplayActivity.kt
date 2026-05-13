package com.shvarsman.lab6task4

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shvarsman.lab6task4.ui.theme.Lab6task4Theme

class DisplayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab6task4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DisplayScreen(
                        modifier = Modifier.padding(innerPadding),
                        dbHelper = DBHelper(this)
                    )
                }
            }
        }
    }
}

@Composable
fun DisplayScreen(modifier: Modifier, dbHelper: DBHelper) {
    var cars by remember { mutableStateOf(listOf<Automobile>()) }
    // Получаем контекст для закрытия активности
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val db = dbHelper.readableDatabase
        val newList = mutableListOf<Automobile>()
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
                newList.add(Automobile(id, make, serial, year, color, inspectionYear, price))
            } while (cursor.moveToNext())
        }
        cursor.close()
        cars = newList
    }

    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "Список Автомобилей", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (cars.isEmpty()) {
            Text("Записей нет")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cars) { car ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("ID: ${car.id} | Марка: ${car.make}", style = MaterialTheme.typography.titleMedium)
                            Text("Серийный номер: ${car.serialNumber}", style = MaterialTheme.typography.bodyMedium)
                            Text("Год выпуска: ${car.year}", style = MaterialTheme.typography.bodyMedium)
                            Divider(modifier = Modifier.padding(vertical = 4.dp))
                            Text("Цвет: ${car.color}", style = MaterialTheme.typography.labelMedium)
                            Text("Год техосмотра: ${car.inspectionYear}", style = MaterialTheme.typography.labelMedium)
                            Text("Цена: ${car.price} руб.", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        // Исправлено: вызываем finish() через контекст
        Button(onClick = { (context as? ComponentActivity)?.finish() }, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}