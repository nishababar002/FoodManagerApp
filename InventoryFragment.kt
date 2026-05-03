package com.example.foodmanagerapp.fragment


import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodmanagerapp.R
import com.example.foodmanagerapp.adapter.InventoryAdapter
import com.example.foodmanagerapp.databinding.FragmentInventoryBinding
import com.example.foodmanagerapp.model.InventoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    private val inventoryList = ArrayList<InventoryItem>()
    private lateinit var adapter: InventoryAdapter

    private var databaseRef: DatabaseReference? = null
    private var valueEventListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        adapter = InventoryAdapter(
            items = inventoryList,

            // 🔹 Normal Click → Open Recipe
            onItemClick = { item ->

                val fragment = RecipeFragment()

                parentFragmentManager.beginTransaction()
                    .setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                    )
                    .replace(R.id.frame_container, fragment)
                    .addToBackStack(null)
                    .commit()
            },

            // 🔹 Long Click → Delete
            onItemLongClick = { item ->
                showDeleteDialog(item)
            }
        )

        binding.recyclerViewInventory.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerViewInventory.adapter = adapter

        loadInventory()
    }

    private fun loadInventory() {

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        databaseRef = FirebaseDatabase.getInstance()
            .getReference("Inventory")
            .child(user.uid)

        valueEventListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                inventoryList.clear()

                for (itemSnapshot in snapshot.children) {

                    val item = itemSnapshot.getValue(InventoryItem::class.java)

                    if (item != null) {

                        val itemWithId = item.copy(
                            id = itemSnapshot.key ?: ""
                        )

                        inventoryList.add(itemWithId)
                    }
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Database Error", Toast.LENGTH_SHORT).show()
            }
        }

        databaseRef?.addValueEventListener(valueEventListener!!)
    }

    private fun showDeleteDialog(item: InventoryItem) {

        AlertDialog.Builder(requireContext())
            .setTitle("Delete Item")
            .setMessage("Delete ${item.name}?")
            .setPositiveButton("Yes") { _, _ ->

                val userId =
                    FirebaseAuth.getInstance().currentUser?.uid
                        ?: return@setPositiveButton

                FirebaseDatabase.getInstance()
                    .getReference("Inventory")
                    .child(userId)
                    .child(item.id)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Item Deleted", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Delete Failed", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()

        // Remove listener to prevent memory leak
        if (databaseRef != null && valueEventListener != null) {
            databaseRef!!.removeEventListener(valueEventListener!!)
        }

        _binding = null
    }
}