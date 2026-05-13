package com.shvarsman.lab6task7_6.dao

import androidx.room.*
import com.shvarsman.lab6task7_6.data.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UniversityDao {
    // Вставка данных (для первоначального наполнения)
    @Insert
    suspend fun insertTeacher(teacher: TeacherEntity): Long
    @Insert
    suspend fun insertDiscipline(discipline: DisciplineEntity)

    // 1. Вывод всех записей (JOIN таблиц)
    @Query("SELECT t.name, d.discipline_name, d.lecture_hours, d.lab_hours FROM teachers t JOIN disciplines d ON t.id = d.teacher_id")
    fun getAllTeachers(): Flow<List<TeacherInfo>>

    // 2. Агрегирующая функция (SUM всех часов)
    @Query("SELECT SUM(lecture_hours + lab_hours) FROM disciplines")
    fun getTotalHoursSum(): Flow<Int?>

    // 3. Фильтрация (часы > значения)
    @Query("SELECT t.name, d.discipline_name, d.lecture_hours, d.lab_hours FROM teachers t JOIN disciplines d ON t.id = d.teacher_id WHERE (d.lecture_hours + d.lab_hours) > :minHours")
    fun filterByHours(minHours: Int): Flow<List<TeacherInfo>>

    // 4. Группировка (по преподавателю)
    @Query("SELECT t.name, SUM(d.lecture_hours + d.lab_hours) as totalHours, COUNT(d.id) as disciplinesCount FROM teachers t JOIN disciplines d ON t.id = d.teacher_id GROUP BY t.name")
    fun groupByTeacher(): Flow<List<TeacherStats>>

    // 5. Сортировка (различные варианты)
    @Query("SELECT t.name, d.discipline_name, d.lecture_hours, d.lab_hours FROM teachers t JOIN disciplines d ON t.id = d.teacher_id ORDER BY t.name ASC")
    fun sortByName(): Flow<List<TeacherInfo>>

    @Query("SELECT t.name, d.discipline_name, d.lecture_hours, d.lab_hours FROM teachers t JOIN disciplines d ON t.id = d.teacher_id ORDER BY d.lecture_hours DESC")
    fun sortByLecture(): Flow<List<TeacherInfo>>

    @Query("SELECT t.name, d.discipline_name, d.lecture_hours, d.lab_hours FROM teachers t JOIN disciplines d ON t.id = d.teacher_id ORDER BY d.lab_hours DESC")
    fun sortByLab(): Flow<List<TeacherInfo>>
}