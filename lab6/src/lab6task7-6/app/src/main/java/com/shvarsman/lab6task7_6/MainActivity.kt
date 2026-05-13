package com.shvarsman.lab6task7_6

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.lab6task7_6.ui.theme.Lab6task76Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Teacher(
    val name: String,
    val lecture: Int,
    val lab: Int
) {
    val total: Int get() = lecture + lab
}

class MainViewModel(private val resolver: ContentResolver) : ViewModel() {

    private val _list = MutableStateFlow<List<Teacher>>(emptyList())
    val list: StateFlow<List<Teacher>> = _list

    private val URI = Uri.parse("content://com.example.university.provider/teachers")

    fun loadAll() {
        val result = mutableListOf<Teacher>()

        val cursor: Cursor? = resolver.query(URI, null, null, null, null)

        cursor?.use {
            while (it.moveToNext()) {
                result.add(
                    Teacher(
                        name = it.getString(0),
                        lecture = it.getInt(2),
                        lab = it.getInt(3)
                    )
                )
            }
        }

        _list.value = result
    }

    fun filter(min: Int) {
        val result = mutableListOf<Teacher>()

        val cursor = resolver.query(
            URI,
            null,
            "lecture_hours + lab_hours > ?",
            arrayOf(min.toString()),
            null
        )

        cursor?.use {
            while (it.moveToNext()) {
                result.add(
                    Teacher(
                        it.getString(0),
                        it.getInt(2),
                        it.getInt(3)
                    )
                )
            }
        }

        _list.value = result
    }

    fun sort() {
        val result = mutableListOf<Teacher>()

        val cursor = resolver.query(
            URI,
            null,
            null,
            null,
            "lecture_hours DESC"
        )

        cursor?.use {
            while (it.moveToNext()) {
                result.add(
                    Teacher(
                        it.getString(0),
                        it.getInt(2),
                        it.getInt(3)
                    )
                )
            }
        }

        _list.value = result
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(contentResolver) as T
                }
            })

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
fun App(
    modifier: Modifier,
    vm: MainViewModel
) {
    val list by vm.list.collectAsState()
    var filterText by remember { mutableStateOf("") }

    Column(modifier = modifier.padding(16.dp)) {

        Row {
            Button(onClick = { vm.loadAll() }) {
                Text("Все")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = { vm.sort() }) {
                Text("Сортировка")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = {
                val value = filterText.toIntOrNull() ?: 0
                vm.filter(value)
            }) {
                Text("Фильтр")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            OutlinedTextField(
                value = filterText,
                onValueChange = { filterText = it },
                label = { Text("Мин часы") }
            )

        }

        LazyColumn {
            items(list) {
                Text("${it.name}: Лек ${it.lecture}, Лаб ${it.lab}, Всего ${it.total}")
            }
        }
    }
}