package com.example.foodmanagerapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.foodmanagerapp.databinding.ItemInventoryBinding
import com.example.foodmanagerapp.model.InventoryItem
import com.example.foodmanagerapp.utils.DateUtils

class ExpiryAdapter(private val items: List<InventoryItem>) :
    RecyclerView.Adapter<ExpiryAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = ItemInventoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = items[position]
        holder.bind(item)
    }

    override fun getItemCount() = items.size

    class ViewHolder(private val binding: ItemInventoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: InventoryItem) {

            binding.foodName.text = item.name
            binding.expiryDate.text = "Expiry: ${item.expiryDate}"
            binding.daysLeft.text =
                DateUtils.getDaysLeft(item.expiryDate)
        }
    }
}