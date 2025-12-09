package com.example.mealplanner.data.api.model

import com.google.gson.annotations.SerializedName

data class DummyJsonRecipeResponse(
    val recipes: List<DummyJsonRecipe>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

data class DummyJsonRecipe(
    val id: Int,
    val name: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    @SerializedName("prepTimeMinutes") val prepTimeMinutes: Int,
    @SerializedName("cookTimeMinutes") val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: String,
    val cuisine: String,
    @SerializedName("caloriesPerServing") val caloriesPerServing: Int,
    val tags: List<String>,
    val userId: Int,
    val image: String,
    val rating: Double,
    @SerializedName("reviewCount") val reviewCount: Int,
    @SerializedName("mealType") val mealType: List<String>
)