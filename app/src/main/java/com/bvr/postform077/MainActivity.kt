package com.bvr.postform077

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    // TextInputLayouts untuk menampilkan error di bawah field
    private lateinit var tilFullName: TextInputLayout
    private lateinit var tilUsername: TextInputLayout
    private lateinit var tilAge: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout

    // EditTexts untuk mengambil nilai
    private lateinit var etFullName: EditText
    private lateinit var etUsername: EditText
    private lateinit var etAge: EditText // Field Usia
    private lateinit var etEmail: EditText // Field Email
    private lateinit var etPassword: EditText
    private lateinit var etRePassword: EditText // Confirm Password

    private lateinit var rgGender: RadioGroup
    private lateinit var tvPasswordError: TextView
    private lateinit var btnSubmit: Button // ID Tombol disesuaikan menjadi btnSubmit

    // List of all TextInputEditTexts untuk mempermudah pengecekan
    private val allEditTexts by lazy {
        listOf(etFullName, etUsername, etAge, etEmail, etPassword, etRePassword)
    }

    // List of all TextInputLayouts untuk menghapus error
    private val allTextInputLayouts by lazy {
        listOf(tilFullName, tilUsername, tilAge, tilEmail, tilPassword, tilConfirmPassword)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi TextInputLayouts
        tilFullName = findViewById(R.id.tilFullName)
        tilUsername = findViewById(R.id.tilUsername)
        tilAge = findViewById(R.id.tilAge)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword)

        // Inisialisasi EditTexts
        etFullName = findViewById(R.id.etFullName)
        etUsername = findViewById(R.id.etUsername)
        etAge = findViewById(R.id.etAge)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etRePassword = findViewById(R.id.etRePassword)

        // Inisialisasi komponen lain
        rgGender = findViewById(R.id.rgGender)
        tvPasswordError = findViewById(R.id.tvPasswordError)
        btnSubmit = findViewById(R.id.btnSubmit) // Menggunakan ID btnSubmit

        // Tambahkan TextWatcher ke semua EditText untuk validasi real-time
        val formWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                checkFormStatus()
            }
        }

        allEditTexts.forEach { it.addTextChangedListener(formWatcher) }

        // Listener untuk tombol Submit
        btnSubmit.setOnClickListener {
            if (validateFormOnSubmit()) {
                handleSubmission()
            }
        }
    }

    // Fungsi untuk mengaktifkan/menonaktifkan tombol dan cek kecocokan password
    private fun checkFormStatus() {
        val password = etPassword.text.toString()
        val rePassword = etRePassword.text.toString()

        // 1. Cek semua field terisi
        val isAllFieldsFilled = allEditTexts.all { it.text.isNotEmpty() }

        // 2. Cek kecocokan password (hanya jika keduanya sudah diisi)
        val isPasswordMatch = password.isNotEmpty() && rePassword.isNotEmpty() && password == rePassword

        // 3. Update status tombol
        btnSubmit.isEnabled = isAllFieldsFilled && isPasswordMatch

        // Catatan: Asumsikan R.color.blue ada. Jika tidak, ganti dengan warna bawaan (e.g., android.R.color.holo_blue_light)
        btnSubmit.backgroundTintList = if (btnSubmit.isEnabled) {
            ContextCompat.getColorStateList(this, R.color.blue)
        } else {
            ContextCompat.getColorStateList(this, android.R.color.darker_gray)
        }

        // 4. Update pesan error password
        if (password.isNotEmpty() && rePassword.isNotEmpty() && password != rePassword) {
            tvPasswordError.visibility = View.VISIBLE
        } else {
            tvPasswordError.visibility = View.GONE
        }

        // Hapus semua error TIL saat user mulai mengetik lagi
        allTextInputLayouts.forEach { it.error = null }
    }

    // Fungsi validasi yang dijalankan saat tombol SUBMIT ditekan
    private fun validateFormOnSubmit(): Boolean {
        var isValid = true

        // Membersihkan error sebelumnya
        allTextInputLayouts.forEach { it.error = null }

        // Cek field kosong dan tampilkan error di bawahnya

        // Full Name
        if (etFullName.text.isNullOrBlank()) { tilFullName.error = "Mohon isi Full Name"; isValid = false }
        // Username
        if (etUsername.text.isNullOrBlank()) { tilUsername.error = "Mohon isi Username"; isValid = false }

        // Age (cek kosong + cek angka)
        val ageText = etAge.text.toString()
        if (ageText.isNullOrBlank()) { tilAge.error = "Mohon isi Age"; isValid = false }
        else if (ageText.toIntOrNull() == null) { tilAge.error = "Age harus berupa angka"; isValid = false }

        // Email
        if (etEmail.text.isNullOrBlank()) { tilEmail.error = "Mohon isi Email"; isValid = false }
        // Password
        if (etPassword.text.isNullOrBlank()) { tilPassword.error = "Mohon isi Password"; isValid = false }
        // Confirm Password
        if (etRePassword.text.isNullOrBlank()) { tilConfirmPassword.error = "Mohon ulangi Password"; isValid = false }

        // Cek kecocokan password lagi
        val password = etPassword.text.toString()
        val rePassword = etRePassword.text.toString()
        if (password.isNotEmpty() && rePassword.isNotEmpty() && password != rePassword) {
            tvPasswordError.visibility = View.VISIBLE
            isValid = false
        } else if (password.isNotEmpty() && rePassword.isNotEmpty() && password == rePassword) {
            tvPasswordError.visibility = View.GONE
        }


        // Peringatan umum di bawah (Toast)
        if (!isValid) {
            Toast.makeText(this, "⚠️ Gagal Submit! Mohon lengkapi semua data pendaftaran.", Toast.LENGTH_LONG).show()
        }

        return isValid
    }

    // Fungsi untuk mengirim data
    private fun handleSubmission() {
        // Asumsi ID rbMale dan rbFemale di layout
        val selectedId = rgGender.checkedRadioButtonId
        val genderButton: RadioButton = findViewById(selectedId)
        val gender = genderButton.text.toString()

        // Kirim data lengkap ke ResultActivity
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("EXTRA_FULL_NAME", etFullName.text.toString())
            putExtra("EXTRA_USERNAME", etUsername.text.toString())
            putExtra("EXTRA_AGE", etAge.text.toString())
            putExtra("EXTRA_EMAIL", etEmail.text.toString())
            putExtra("EXTRA_GENDER", gender)
        }
        startActivity(intent)
    }
}
