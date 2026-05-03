package com.example.foodmanagerapp

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodmanagerapp.adapter.InventoryAdapter
import com.example.foodmanagerapp.databinding.ActivityInventoryBinding
import com.example.foodmanagerapp.model.InventoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class InventoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInventoryBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: InventoryAdapter
    private val itemList = ArrayList<InventoryItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        database = FirebaseDatabase.getInstance()
            .getReference("Inventory")
            .child(userId)

        adapter = InventoryAdapter(
            itemList,
            onItemClick = { item ->
                Toast.makeText(this, "Clicked: ${item.name}", Toast.LENGTH_SHORT).show()
            },
            onItemLongClick = { item ->
                showDeleteDialog(item)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        loadData()

        binding.btnAdd.setOnClickListener {

            val name = binding.etName.text.toString().trim()
            val quantity = binding.etQuantity.text.toString().trim()

            if (name.isNotEmpty() && quantity.isNotEmpty()) {

                val itemId = database.push().key ?: return@setOnClickListener

                val newItem = InventoryItem(
                    id = itemId,
                    name = name,
                    expiryDate = "",
                    category = "",
                    addedOn = System.currentTimeMillis()
                )

                database.child(itemId).setValue(newItem)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Added!", Toast.LENGTH_SHORT).show()
                        binding.etName.text.clear()
                        binding.etQuantity.text.clear()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed!", Toast.LENGTH_SHORT).show()
                    }

            } else {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadData() {

        database.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                itemList.clear()
                for (data in snapshot.children) {
                    val item = data.getValue(InventoryItem::class.java)
                    item?.let { itemList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showDeleteDialog(item: InventoryItem) {

        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Delete ${item.name}?")
            .setPositiveButton("Yes") { _, _ ->
                database.child(item.id).removeValue()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}