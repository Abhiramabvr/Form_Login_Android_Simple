package com.bvr.postform077

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val tvResultFullName: TextView = findViewById(R.id.tvResultFullName)
        val tvResultUsername: TextView = findViewById(R.id.tvResultUsername)
        val tvResultAge: TextView = findViewById(R.id.tvResultAge)
        val tvResultGender: TextView = findViewById(R.id.tvResultGender)

        // Ambil data dari Intent
        val fullName = intent.getStringExtra("EXTRA_FULL_NAME")
        val username = intent.getStringExtra("EXTRA_USERNAME")
        val age = intent.getStringExtra("EXTRA_AGE")
        val gender = intent.getStringExtra("EXTRA_GENDER")

        // Tampilkan data
        tvResultFullName.text = "Nama Lengkap: $fullName"
        tvResultUsername.text = "Username: $username"
        tvResultAge.text = "Umur: $age"
        tvResultGender.text = "Jenis Kelamin: $gender"
    }
}
