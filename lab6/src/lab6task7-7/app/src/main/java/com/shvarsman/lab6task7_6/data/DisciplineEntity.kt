package com.shvarsman.lab6task7_6.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "disciplines",
    foreignKeys = [ForeignKey(
        entity = TeacherEntity::class,
        parentColumns = ["id"],
        childColumns = ["teacher_id"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class DisciplineEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teacher_id: Int,
    val discipline_name: String,
    val lecture_hours: Int,
    val lab_hours: Int
)