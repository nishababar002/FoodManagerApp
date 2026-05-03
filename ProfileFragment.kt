package com.example.foodmanagerapp.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.foodmanagerapp.LoginActivity
import com.example.foodmanagerapp.R
import com.example.foodmanagerapp.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()

    // ---------- IMAGE PICKER ----------
    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let {

                requireContext().contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                val prefs =
                    requireContext().getSharedPreferences("profile", 0)

                prefs.edit().putString("avatar_uri", it.toString()).apply()

                Glide.with(this)
                    .load(it)
                    .circleCrop()
                    .into(binding.imgAvatar)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        binding.tvUserEmail.text = auth.currentUser?.email ?: "No Email"

        setupAvatar()
        setupUsername()
        setupInventoryCount()
        setupThemeSwitch()
        setupLogout()
        setupClearData()
        setupEmailVerification()

        return binding.root
    }

    // ---------- AVATAR ----------
    private fun setupAvatar() {

        val prefs =
            requireContext().getSharedPreferences("profile", 0)

        val savedUri = prefs.getString("avatar_uri", null)

        savedUri?.let {
            Glide.with(this)
                .load(Uri.parse(it))
                .circleCrop()
                .into(binding.imgAvatar)
        }

        binding.btnChangeAvatar.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        binding.btnRemoveAvatar.setOnClickListener {
            binding.imgAvatar.setImageResource(R.drawable.ic_profile)
            prefs.edit().remove("avatar_uri").apply()
        }
    }

    // ---------- USERNAME ----------
    private fun setupUsername() {

        val user = auth.currentUser ?: return
        val userId = user.uid

        val dbRef = FirebaseDatabase.getInstance()
            .getReference("Users")
            .child(userId)
            .child("username")

        // Load saved username
        dbRef.get().addOnSuccessListener {
            val name = it.value?.toString()
            binding.etUsername.setText(name ?: "")
        }

        // Save username
        binding.btnSaveUsername.setOnClickListener {

            val newName =
                binding.etUsername.text.toString().trim()

            if (newName.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Enter username",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            dbRef.setValue(newName)
                .addOnSuccessListener {
                    Toast.makeText(
                        requireContext(),
                        "Username Saved",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        requireContext(),
                        "Save Failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    // ---------- INVENTORY COUNT ----------
    private fun setupInventoryCount() {

        val userId = auth.currentUser?.uid ?: return

        FirebaseDatabase.getInstance()
            .getReference("Inventory")
            .child(userId)
            .get()
            .addOnSuccessListener {
                val count = it.childrenCount
                binding.tvItemCount.text =
                    "Total Items: $count"
            }
    }

    // ---------- EMAIL VERIFY ----------
    private fun setupEmailVerification() {

        if (auth.currentUser?.isEmailVerified == false) {
            binding.btnVerifyEmail.visibility = View.VISIBLE
        }

        binding.btnVerifyEmail.setOnClickListener {
            auth.currentUser?.sendEmailVerification()
            Toast.makeText(
                requireContext(),
                "Verification Email Sent",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ---------- DARK MODE ----------
    private fun setupThemeSwitch() {

        val pref =
            requireActivity().getSharedPreferences("theme", 0)

        binding.switchDarkMode.isChecked =
            pref.getBoolean("dark", false)

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->

            pref.edit().putBoolean("dark", isChecked).apply()

            if (isChecked)
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )
            else
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )
        }
    }

    // ---------- LOGOUT ----------
    private fun setupLogout() {

        binding.btnLogout.setOnClickListener {

            auth.signOut()

            val intent =
                Intent(requireContext(), LoginActivity::class.java)

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
        }
    }

    // ---------- CLEAR INVENTORY ----------
    private fun setupClearData() {

        binding.btnClearData.setOnClickListener {

            val userId = auth.currentUser?.uid ?: return@setOnClickListener

            FirebaseDatabase.getInstance()
                .getReference("Inventory")
                .child(userId)
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(
                        requireContext(),
                        "Inventory Cleared",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}