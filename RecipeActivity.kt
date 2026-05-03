package com.example.foodmanagerapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.foodmanagerapp.databinding.ActivityRecipeBinding
import com.example.foodmanagerapp.fragment.RecipeFragment

class RecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, RecipeFragment())
                .commit()
        }
    }
}
