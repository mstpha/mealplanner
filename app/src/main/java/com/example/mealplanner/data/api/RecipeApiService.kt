package com.example.mealplanner.data.api

import com.example.mealplanner.data.api.model.DummyJsonRecipeResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RecipeApiService {

    @GET("recipes")
    suspend fun getRecipes(
        @Query("limit") limit: Int = 30,
        @Query("skip") skip: Int = 0
    ): DummyJsonRecipeResponse

    @GET("recipes/search")
    suspend fun searchRecipes(
        @Query("q") query: String
    ): DummyJsonRecipeResponse
}