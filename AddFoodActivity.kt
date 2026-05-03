package com.example.foodmanagerapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.foodmanagerapp.fragment.AddFoodFragment

class AddFoodActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_food)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddFoodFragment())
                .commit()
        }
    }
}