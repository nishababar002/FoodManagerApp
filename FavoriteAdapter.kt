package com.example.foodmanagerapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.foodmanagerapp.databinding.ItemRecipeBinding
import com.example.foodmanagerapp.model.FavoriteRecipe

class FavoriteAdapter(
    private val list: List<FavoriteRecipe>,
    private val onClick: (FavoriteRecipe) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {

    inner class FavoriteViewHolder(val binding: ItemRecipeBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FavoriteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {

        val recipe = list[position]

        holder.binding.tvTitle.text = recipe.title
        holder.binding.tvMatchPercent.text = ""

        Glide.with(holder.itemView.context)
            .load(recipe.image)
            .into(holder.binding.ivRecipe)

        holder.binding.btnFavorite.visibility = android.view.View.GONE

        holder.itemView.setOnClickListener {
            onClick(recipe)
        }
    }

    override fun getItemCount(): Int = list.size
}