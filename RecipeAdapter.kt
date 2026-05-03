package com.example.foodmanagerapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.foodmanagerapp.R
import com.example.foodmanagerapp.databinding.ItemRecipeBinding
import com.example.foodmanagerapp.model.FavoriteRecipe
import com.example.foodmanagerapp.services.RecipeItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RecipeAdapter(
    private var recipeList: List<RecipeItem>,
    private val onClick: (RecipeItem) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    inner class RecipeViewHolder(
        private val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: RecipeItem) {

            // 🔹 Set title
            binding.tvTitle.text = recipe.title

            // 🔹 Load image
            Glide.with(binding.root.context)
                .load(recipe.image)
                .into(binding.ivRecipe)

            // 🔹 Match percentage (Hidden for general search)
            binding.tvMatchPercent.visibility = View.GONE

            // 🔹 Always show heart
            binding.btnFavorite.visibility = View.VISIBLE

            val userId = auth.currentUser?.uid

            if (userId != null) {

                val favRef = database.getReference("Favorites")
                    .child(userId)
                    .child(recipe.id.toString())

                // 🔹 Check if already favorite
                favRef.get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        binding.btnFavorite.setImageResource(R.drawable.ic_favorite_filled)
                    } else {
                        binding.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
                    }
                }

                // 🔹 Toggle favorite
                binding.btnFavorite.setOnClickListener {

                    favRef.get().addOnSuccessListener { snapshot ->

                        if (snapshot.exists()) {
                            favRef.removeValue()
                            binding.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
                        } else {
                            val favoriteRecipe = FavoriteRecipe(
                                id = recipe.id,
                                title = recipe.title,
                                image = recipe.image
                            )
                            favRef.setValue(favoriteRecipe)
                            binding.btnFavorite.setImageResource(R.drawable.ic_favorite_filled)
                        }
                    }
                }

            } else {
                binding.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
                binding.btnFavorite.setOnClickListener(null)
            }

            // 🔹 Open detail screen
            binding.root.setOnClickListener {
                onClick(recipe)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(recipeList[position])
    }

    override fun getItemCount(): Int = recipeList.size

    fun updateData(newList: List<RecipeItem>) {
        recipeList = newList
        notifyDataSetChanged()
    }
}
