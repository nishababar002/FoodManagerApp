package com.example.foodmanagerapp.fragment

import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.foodmanagerapp.BuildConfig
import com.example.foodmanagerapp.databinding.FragmentRecipeDetailBinding
import com.example.foodmanagerapp.services.RecipeRetrofit
import kotlinx.coroutines.launch

class RecipeDetailFragment : Fragment() {

    private var recipeId: Int = 0

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_ID = "recipe_id"

        fun newInstance(id: Int): RecipeDetailFragment {
            val fragment = RecipeDetailFragment()
            val bundle = Bundle()
            bundle.putInt(ARG_ID, id)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recipeId = arguments?.getInt(ARG_ID) ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadRecipeDetails()
    }

    private fun loadRecipeDetails() {

        lifecycleScope.launch {

            try {

                val response = RecipeRetrofit.api.getRecipeDetail(
                    id = recipeId,
                    apiKey = BuildConfig.SPOON_API_KEY
                )

                if (!isAdded || _binding == null) return@launch

                // Image
                Glide.with(this@RecipeDetailFragment)
                    .load(response.image)
                    .into(binding.recipeImage)

                // Title
                binding.recipeTitle.text = response.title

                // Ingredients
                binding.ingredientsText.text =
                    response.extendedIngredients.joinToString("\n") {
                        "• ${it.original}"
                    }

                // ✅ Instructions as paragraph
                binding.instructionsText.text =
                    Html.fromHtml(
                        response.instructions ?: "No instructions available",
                        Html.FROM_HTML_MODE_COMPACT
                    )

            } catch (e: Exception) {

                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        "Failed to load recipe details",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}