package com.example.foodmanagerapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.foodmanagerapp.databinding.ActivityForgotBinding
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.resetBtn.setOnClickListener {
            FirebaseAuth.getInstance()
                .sendPasswordResetEmail(binding.email.text.toString())
            Toast.makeText(this, "Reset Email Sent", Toast.LENGTH_SHORT).show()
        }
    }
}
