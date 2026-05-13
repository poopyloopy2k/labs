package com.shvarsman.lab6task7_6.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.shvarsman.lab6task7_6.dao.UniversityDao
import com.shvarsman.lab6task7_6.data.DisciplineEntity
import com.shvarsman.lab6task7_6.data.TeacherEntity
import java.util.concurrent.Executors

@Database(entities = [TeacherEntity::class, DisciplineEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun universityDao(): UniversityDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "university_room.db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            Executors.newSingleThreadExecutor().execute {
                                INSTANCE?.let { database ->
                                    val dao = database.universityDao()

                                    db.execSQL(
                                        "INSERT INTO teachers (name) VALUES ('Иванов'), ('Петров')"
                                    )

                                    db.execSQL(
                                        """INSERT INTO disciplines (teacher_id, discipline_name, lecture_hours, lab_hours) 
                                           VALUES 
                                           (1, 'Математика', 30, 20),
                                           (1, 'Физика', 20, 10),
                                           (2, 'Информатика', 40, 30)"""
                                    )
                                }
                            }
                        }
                    })
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}