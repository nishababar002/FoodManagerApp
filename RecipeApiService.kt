package com.example.foodmanagerapp.services

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeApiService {

    // ✅ MAIN SEARCH (CORRECT)
    @GET("recipes/complexSearch")
    suspend fun searchRecipe(
        @Query("query") food: String,
        @Query("type") type: String = "", // dynamic filter
        @Query("number") number: Int = 10,
        @Query("addRecipeInformation") addInfo: Boolean = true,
        @Query("apiKey") apiKey: String
    ): RecipeSearchResponse


    // ✅ DETAILS
    @GET("recipes/{id}/information")
    suspend fun getRecipeDetail(
        @Path("id") id: Int,
        @Query("apiKey") apiKey: String
    ): RecipeDetailResponse


    // ⚠️ KEEP BUT DO NOT USE FOR SEARCH
    @GET("recipes/findByIngredients")
    suspend fun findRecipesByIngredients(
        @Query("ingredients") ingredients: String,
        @Query("number") number: Int,
        @Query("apiKey") apiKey: String
    ): List<IngredientRecipeItem>
}