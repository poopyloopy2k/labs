package com.shvarsman.lab6task7_6

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, "university.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE teachers(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE disciplines(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                teacher_id INTEGER,
                discipline_name TEXT,
                lecture_hours INTEGER,
                lab_hours INTEGER
            )
        """)

        db.execSQL("""
            INSERT INTO teachers(name) VALUES ('Иванов'), ('Петров')
        """)

        db.execSQL("""
            INSERT INTO disciplines(teacher_id, discipline_name, lecture_hours, lab_hours)
            VALUES
            (1,'Математика',30,20),
            (1,'Физика',20,10),
            (2,'Информатика',40,30)
        """)

        db.execSQL("""
            CREATE VIEW teachers_view AS
            SELECT t.name,
                   d.discipline_name,
                   d.lecture_hours,
                   d.lab_hours
            FROM teachers t
            JOIN disciplines d ON t.id = d.teacher_id
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
}
