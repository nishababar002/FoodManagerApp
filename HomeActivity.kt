package com.example.foodmanagerapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.foodmanagerapp.databinding.ActivityHomeBinding
import com.example.foodmanagerapp.fragment.FavoriteFragment
import com.example.foodmanagerapp.fragment.HomeFragment
import com.example.foodmanagerapp.fragment.InventoryFragment
import com.example.foodmanagerapp.fragment.ProfileFragment
import com.example.foodmanagerapp.fragment.RecipeFragment

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Default Fragment
        loadFragment(HomeFragment())

        binding.bottomNavigation.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.menu_home-> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.menu_inventory -> {
                    loadFragment(InventoryFragment())
                    true
                }

                R.id.menu_recipe -> {
                    loadFragment(RecipeFragment())
                    true
                }

                R.id.nav_favorite -> {
                    loadFragment(FavoriteFragment())
                    true
                }


                R.id.menu_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }

                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_container, fragment)
            .commit()
    }
}