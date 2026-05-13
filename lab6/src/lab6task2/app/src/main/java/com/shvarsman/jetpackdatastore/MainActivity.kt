package com.shvarsman.jetpackdatastore

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.* import androidx.appcompat.widget.SwitchCompat // Импорт именно для SwitchCompat
import androidx.lifecycle.asLiveData
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context

class MainActivity : AppCompatActivity() {
    lateinit var userManager: UserManager
    var age = 0
    var fname = ""
    var lname = ""
    var gender = ""

    // View переменные
    private lateinit var tv_age: TextView
    private lateinit var tv_fname: TextView
    private lateinit var tv_lname: TextView
    private lateinit var tv_gender: TextView
    private lateinit var btn_save: Button
    private lateinit var et_fname: EditText
    private lateinit var et_lname: EditText
    private lateinit var et_age: EditText
    private lateinit var switch_gender: SwitchCompat // Изменено на SwitchCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Связываем переменные с ID из XML
        tv_age = findViewById(R.id.tv_age)
        tv_fname = findViewById(R.id.tv_fname)
        tv_lname = findViewById(R.id.tv_lname)
        tv_gender = findViewById(R.id.tv_gender)
        btn_save = findViewById(R.id.btn_save)
        et_fname = findViewById(R.id.et_fname)
        et_lname = findViewById(R.id.et_lname)
        et_age = findViewById(R.id.et_age)
        switch_gender = findViewById(R.id.switch_gender)

        userManager = UserManager(dataStore)

        buttonSave()
        observeData()
    }

    private fun observeData() {
        userManager.userAgeFlow.asLiveData().observe(this) {
            it?.let {
                age = it
                tv_age.text = "Age: $it"
            }
        }

        userManager.userFirstNameFlow.asLiveData().observe(this) {
            it?.let {
                fname = it
                tv_fname.text = "First Name: $it"
            }
        }

        userManager.userLastNameFlow.asLiveData().observe(this) {
            it?.let {
                lname = it
                tv_lname.text = "Last Name: $it"
            }
        }

        userManager.userGenderFlow.asLiveData().observe(this) {
            it?.let {
                gender = if (it) "Male" else "Female"
                tv_gender.text = "Gender: $gender"
            }
        }
    }

    private fun buttonSave() {
        btn_save.setOnClickListener {
            fname = et_fname.text.toString()
            lname = et_lname.text.toString()
            val ageInput = et_age.text.toString()
            age = if (ageInput.isNotEmpty()) ageInput.toInt() else 0
            val isMale = switch_gender.isChecked

            GlobalScope.launch {
                userManager.storeUser(age, fname, lname, isMale)
            }

            // Опционально: очистка полей после сохранения
            et_fname.text.clear()
            et_lname.text.clear()
            et_age.text.clear()
        }
    }
}