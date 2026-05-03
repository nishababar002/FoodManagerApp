package com.example.foodmanagerapp.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodmanagerapp.BuildConfig
import com.example.foodmanagerapp.R
import com.example.foodmanagerapp.adapter.RecipeAdapter
import com.example.foodmanagerapp.databinding.FragmentRecipeBinding
import com.example.foodmanagerapp.services.RecipeRetrofit
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

class RecipeFragment : Fragment() {

    private var _binding: FragmentRecipeBinding? = null
    private val binding get() = _binding!!

    private lateinit var recipeAdapter: RecipeAdapter
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recipeAdapter = RecipeAdapter(emptyList()) { recipe ->
            openRecipeDetail(recipe.id)
        }

        binding.recipeRecyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recipeRecyclerView.adapter = recipeAdapter

        // 🔍 Search button
        binding.btnSearch.setOnClickListener {
            val searchText = binding.etSearch.text.toString().trim()
            if (searchText.isNotEmpty()) {
                fetchRecipes(searchText)
            } else {
                Toast.makeText(requireContext(), "Enter recipe name", Toast.LENGTH_SHORT).show()
            }
        }

        // 📦 Inventory suggestion
        fetchInventoryAndSuggest()
    }

    // 🔥 GET TYPE (IMPORTANT)
    private fun getRecipeType(query: String): String {
        return when {
            query.contains("cake", true) -> "dessert"
            query.contains("sweet", true) -> "dessert"

            query.contains("chicken", true) -> "main course"
            query.contains("paneer", true) -> "main course"

            query.contains("juice", true) -> "drink"
            query.contains("tea", true) -> "drink"

            else -> ""
        }
    }

    // 📦 Inventory suggestion (unchanged)
    private fun fetchInventoryAndSuggest() {

        val userId = auth.currentUser?.uid ?: return

        FirebaseDatabase.getInstance()
            .getReference("Inventory")
            .child(userId)
            .get()
            .addOnSuccessListener { snapshot ->

                if (_binding == null) return@addOnSuccessListener

                if (!snapshot.exists()) return@addOnSuccessListener

                val ingredientList = mutableListOf<String>()

                for (item in snapshot.children) {
                    val name = item.child("name").value?.toString()
                    if (!name.isNullOrEmpty()) {
                        ingredientList.add(name)
                    }
                }

                if (ingredientList.isNotEmpty()) {
                    val query = ingredientList.joinToString(",")
                    fetchRecipes(query)
                }
            }
    }

    // ✅ FINAL SEARCH FUNCTION (FIXED)
    private fun fetchRecipes(query: String) {

        lifecycleScope.launch {

            try {

                val type = getRecipeType(query)

                val response = RecipeRetrofit.api.searchRecipe(
                    food = query,
                    type = type,
                    apiKey = BuildConfig.SPOON_API_KEY
                )

                if (_binding == null) return@launch

                val recipes = response.results

                if (recipes.isEmpty()) {
                    Toast.makeText(requireContext(), "No recipes found", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                recipeAdapter.updateData(recipes)

            } catch (e: Exception) {

                if (_binding == null) return@launch

                Toast.makeText(requireContext(), "Failed to load recipes", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openRecipeDetail(recipeId: Int) {

        parentFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
            )
            .add(R.id.frame_container, RecipeDetailFragment.newInstance(recipeId))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}