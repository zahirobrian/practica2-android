package com.example.practica2

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.practica2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        if (SessionManager.isLoggedIn(this)) {
            startActivity(Intent(this, TasksActivity::class.java))
            finish(); return
        }

        b.btnLogin.setOnClickListener { startActivity(Intent(this, LoginActivity::class.java)) }
        b.btnRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
    }
}