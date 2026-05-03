package com.example.foodmanagerapp.fragment

import com.example.foodmanagerapp.fragment.FavoriteFragment
import com.example.foodmanagerapp.fragment.HomeFragment
import com.example.foodmanagerapp.fragment.RecipeFragment
import com.example.foodmanagerapp.fragment.ProfileFragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodmanagerapp.adapter.FavoriteAdapter
import com.example.foodmanagerapp.databinding.FragmentFavoriteBinding
import com.example.foodmanagerapp.model.FavoriteRecipe
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val userId = auth.currentUser?.uid ?: return

        binding.recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        database.getReference("Favorites")
            .child(userId)
            .get()
            .addOnSuccessListener { snapshot ->

                val list = mutableListOf<FavoriteRecipe>()

                for (child in snapshot.children) {
                    val recipe = child.getValue(FavoriteRecipe::class.java)
                    if (recipe != null) {
                        list.add(recipe)
                    }
                }

                binding.recyclerView.adapter =
                    FavoriteAdapter(list) { recipe ->
                        // open detail
                    }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}