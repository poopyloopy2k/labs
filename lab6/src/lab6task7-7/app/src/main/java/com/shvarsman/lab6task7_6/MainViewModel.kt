package com.shvarsman.lab6task7_6

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shvarsman.lab6task7_6.data.TeacherInfo
import com.shvarsman.lab6task7_6.data.TeacherStats
import com.shvarsman.lab6task7_6.database.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DisplayMode {
    object All : DisplayMode()
    object Grouped : DisplayMode()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).universityDao()

    private val _list = MutableStateFlow<List<TeacherInfo>>(emptyList())
    val list: StateFlow<List<TeacherInfo>> = _list.asStateFlow()

    private val _statsList = MutableStateFlow<List<TeacherStats>>(emptyList())
    val statsList: StateFlow<List<TeacherStats>> = _statsList.asStateFlow()

    private val _totalSum = MutableStateFlow<Int>(0)
    val totalSum: StateFlow<Int> = _totalSum.asStateFlow()

    private var currentMode: DisplayMode = DisplayMode.All

    init {
        loadAll()
        loadAggregates()
    }

    fun loadAll() {
        currentMode = DisplayMode.All
        viewModelScope.launch {
            dao.getAllTeachers().collect { _list.value = it }
        }
    }

    fun loadGrouped() {
        currentMode = DisplayMode.Grouped
        viewModelScope.launch {
            dao.groupByTeacher().collect { _statsList.value = it }
        }
    }

    fun filter(min: Int) {
        currentMode = DisplayMode.All
        viewModelScope.launch {
            dao.filterByHours(min).collect { _list.value = it }
        }
    }

    fun sortByName() {
        currentMode = DisplayMode.All
        viewModelScope.launch {
            dao.sortByName().collect { _list.value = it }
        }
    }

    fun sortByLecture() {
        currentMode = DisplayMode.All
        viewModelScope.launch {
            dao.sortByLecture().collect { _list.value = it }
        }
    }

    private fun loadAggregates() {
        viewModelScope.launch {
            dao.getTotalHoursSum().collect { _totalSum.value = it ?: 0 }
        }
    }
}