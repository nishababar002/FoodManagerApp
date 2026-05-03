package com.example.foodmanagerapp.services

data class RecipeSearchResponse(
    val results: List<RecipeItem>
)

data class RecipeItem(
    val id: Int,
    val title: String,
    val image: String
)

data class RecipeDetailResponse(
    val title: String,
    val image: String,
    val instructions: String?,
    val extendedIngredients: List<Ingredient>
)

data class Ingredient(
    val original: String
)
data class IngredientRecipeItem(
    val id: Int,
    val title: String,
    val image: String,
    val usedIngredientCount: Int,
    val missedIngredientCount: Int
)