package com.shvarsman.lab6task4

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.util.Log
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.lab6task4.ui.theme.Lab6task4Theme

// 1. Модель данных
data class Contact(val id: Int, val name: String, val email: String)

// 2. Помощник для работы с базой данных (SQLite)
class DBHelper(context: Context) : SQLiteOpenHelper(context, "myDB", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        Log.d("myLogs", "--- onCreate database ---")
        db.execSQL("create table mytable (id integer primary key autoincrement, name text, email text);")
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {}
}

// 3. ViewModel для управления состоянием и логикой
class ContactViewModel(val dbHelper: DBHelper) : ViewModel() {
    val contactList = mutableStateListOf<Contact>()
    private val LOG_TAG = "myLogs"

    fun addContact(name: String, email: String) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("name", name)
            put("email", email)
        }
        val rowID = db.insert("mytable", null, cv)
        Log.d(LOG_TAG, "row inserted, ID = $rowID")
        readContacts() // Сразу обновляем список на экране
    }

    fun readContacts() {
        contactList.clear()
        val db = dbHelper.readableDatabase
        val c = db.rawQuery("SELECT * FROM mytable", null)
        if (c.moveToFirst()) {
            do {
                val id = c.getInt(c.getColumnIndexOrThrow("id"))
                val name = c.getString(c.getColumnIndexOrThrow("name"))
                val email = c.getString(c.getColumnIndexOrThrow("email"))
                contactList.add(Contact(id, name, email))
                Log.d(LOG_TAG, "ID = $id, name = $name, email = $email")
            } while (c.moveToNext())
        } else {
            Log.d(LOG_TAG, "0 rows")
        }
        c.close()
    }

    fun clearDatabase() {
        val db = dbHelper.writableDatabase
        val count = db.delete("mytable", null, null)
        Log.d(LOG_TAG, "deleted rows count = $count")
        contactList.clear()
    }
}

// 4. Основная Activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Создаем DBHelper один раз
        val dbHelper = DBHelper(this)

        setContent {
            Lab6task4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Инициализируем ViewModel, передавая DBHelper
                    val viewModel: ContactViewModel = viewModel(
                        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ContactViewModel(dbHelper) as T
                            }
                        }
                    )
                    ContactScreen(modifier = Modifier.padding(innerPadding), viewModel)
                }
            }
        }
    }
}

// 5. UI на Jetpack Compose
@Composable
fun ContactScreen(
    modifier: Modifier,
    viewModel: ContactViewModel
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(modifier = modifier
        .padding(16.dp)
        .fillMaxSize()) {
        Text(text = "SQLite + Compose", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                if (name.isNotBlank() && email.isNotBlank()) {
                    viewModel.addContact(name, email)
                    name = ""; email = ""
                }
            }, modifier = Modifier.weight(1f)) { Text("Add") }

            Button(
                onClick = { viewModel.readContacts() },
                modifier = Modifier.weight(1f)
            ) { Text("Read") }

            Button(
                onClick = { viewModel.clearDatabase() },
                modifier = Modifier.weight(1f)
            ) { Text("Clear") }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        // Список контактов
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.contactList) { contact ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ID: ${contact.id}", style = MaterialTheme.typography.labelSmall)
                        Text("Name: ${contact.name}", style = MaterialTheme.typography.titleMedium)
                        Text("Email: ${contact.email}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}