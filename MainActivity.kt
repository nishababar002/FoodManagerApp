package com.example.foodmanagerapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.foodmanagerapp.worker.ExpiryCheckWorker
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {

        // 🔥 Apply saved theme BEFORE super.onCreate
        val pref = getSharedPreferences("theme", MODE_PRIVATE)
        val isDark = pref.getBoolean("dark", false)

        if (isDark)
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        else
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        FirebaseApp.initializeApp(this)
        auth = FirebaseAuth.getInstance()

        // 🔹 Start expiry notification worker
        startExpiryWorker()

        // 🔹 Inventory Icon Click
        val inventoryIcon = findViewById<ImageView>(R.id.inventoryIcon)
        inventoryIcon.setOnClickListener {
            startActivity(Intent(this, InventoryActivity::class.java))
        }


        // 🔹 Splash delay (2 seconds)
        Handler(Looper.getMainLooper()).postDelayed({

            val user = auth.currentUser

            if (user != null) {
                startActivity(Intent(this, HomeActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }

            finish()

        }, 2000)
    }

    // ✅ Worker Method (THIS WAS MISSING)
    private fun startExpiryWorker() {

        val workRequest =
            PeriodicWorkRequestBuilder<ExpiryCheckWorker>(
                12,
                TimeUnit.HOURS
            ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "expiry_check",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}