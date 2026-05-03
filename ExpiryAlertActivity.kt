package com.example.foodmanagerapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodmanagerapp.adapter.ExpiryAdapter
import com.example.foodmanagerapp.databinding.ActivityExpiryAlertBinding
import com.example.foodmanagerapp.model.InventoryItem
import com.example.foodmanagerapp.utils.DateUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExpiryAlertActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExpiryAlertBinding
    private lateinit var expiryAdapter: ExpiryAdapter
    private val alertList = ArrayList<InventoryItem>()
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpiryAlertBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // RecyclerView setup
        binding.recyclerViewExpiry.layoutManager = LinearLayoutManager(this)
        expiryAdapter = ExpiryAdapter(alertList)
        binding.recyclerViewExpiry.adapter = expiryAdapter

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            database = FirebaseDatabase.getInstance().getReference("Inventory").child(currentUser.uid)
            loadExpiryAlerts()
        } else {
            // Handle user not logged in
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun loadExpiryAlerts() {
        binding.progressBar.visibility = View.VISIBLE

        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                lifecycleScope.launch(Dispatchers.IO) {
                    val allItems = ArrayList<InventoryItem>()
                    for (data in snapshot.children) {
                        val item = data.getValue(InventoryItem::class.java)
                        if (item != null) {
                            allItems.add(item)
                        }
                    }

                    val expiringItems = allItems.filter { 
                        val daysLeft = DateUtils.getDaysLeftAsLong(it.expiryDate)
                        daysLeft != null && daysLeft <= 7
                    }.sortedBy { 
                        DateUtils.getDaysLeftAsLong(it.expiryDate)
                    }

                    withContext(Dispatchers.Main) {
                        alertList.clear()
                        alertList.addAll(expiringItems)
                        expiryAdapter.notifyDataSetChanged()
                        binding.progressBar.visibility = View.GONE
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBar.visibility = View.GONE
                // Handle error
            }
        })
    }
}
