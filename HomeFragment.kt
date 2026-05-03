package com.example.foodmanagerapp.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.foodmanagerapp.AddFoodActivity
import com.example.foodmanagerapp.ExpiryAlertActivity
import com.example.foodmanagerapp.OcrScannerActivity
import com.example.foodmanagerapp.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Expiry Alert
        binding.cardExpiry.setOnClickListener {
            startActivity(Intent(requireContext(), ExpiryAlertActivity::class.java))
        }

        // Add Food
        binding.cardAddFood.setOnClickListener {
            startActivity(Intent(requireContext(), AddFoodActivity::class.java))
        }

        // Scan Food
        binding.cardScanFood.setOnClickListener {
            startActivity(Intent(requireContext(), OcrScannerActivity::class.java))
        }


    }
}