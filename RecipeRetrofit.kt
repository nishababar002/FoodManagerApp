package com.example.foodmanagerapp.services

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RecipeRetrofit {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.spoonacular.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: RecipeApiService =
        retrofit.create(RecipeApiService::class.java)
}