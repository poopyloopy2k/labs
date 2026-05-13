package com.shvarsman.lab6task7_6.data

data class TeacherInfo(
    val name: String,
    val discipline_name: String,  // Было: discipline
    val lecture_hours: Int,       // Было: lecture
    val lab_hours: Int            // Было: lab
) {
    val total: Int get() = lecture_hours + lab_hours
}