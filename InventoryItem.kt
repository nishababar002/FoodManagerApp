package com.example.foodmanagerapp.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class InventoryItem(
    val id: String = "",
    val name: String = "",
    val expiryDate: String = "",
    val category: String = "",
    val addedOn: Long = 0
)