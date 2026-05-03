package com.example.foodmanagerapp.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.foodmanagerapp.R
import com.example.foodmanagerapp.databinding.FragmentAddFoodBinding
import com.example.foodmanagerapp.model.InventoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class AddFoodFragment : Fragment() {

    private var _binding: FragmentAddFoodBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddFoodBinding.inflate(inflater, container, false)

        // Category Spinner
        val categories = resources.getStringArray(R.array.food_categories)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        binding.spinnerCategory.adapter = adapter

        // Expiry Date Picker
        binding.etExpiryDate.setOnClickListener {
            showDatePickerDialog()
        }

        binding.btnSaveFood.setOnClickListener {
            saveFoodToFirebase()
        }

        return binding.root
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(requireContext(), {
            _, selectedYear, selectedMonth, selectedDay ->
            val selectedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
            binding.etExpiryDate.setText(selectedDate)
        }, year, month, day)

        datePickerDialog.show()
    }

    private fun saveFoodToFirebase() {
        val name = binding.etFoodName.text.toString().trim()
        val expiry = binding.etExpiryDate.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()

        if (name.isEmpty() || expiry.isEmpty()) {
            Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(requireContext(), "Please login again", Toast.LENGTH_SHORT).show()
            return
        }

        val reference = FirebaseDatabase.getInstance().getReference("Inventory").child(userId)
        val itemId = reference.push().key ?: return

        val item = InventoryItem(
            id = itemId,
            name = name,
            expiryDate = expiry,
            category = category,
            addedOn = System.currentTimeMillis()
        )

        reference.child(itemId).setValue(item)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "$name added!", Toast.LENGTH_SHORT).show()
                // Close fragment and go back
                parentFragmentManager.popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
