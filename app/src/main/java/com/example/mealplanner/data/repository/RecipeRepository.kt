package com.example.mealplanner.data.repository

import com.example.mealplanner.data.dao.RecipeDao
import com.example.mealplanner.data.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

class RecipeRepository(private val recipeDao: RecipeDao) {

    val allRecipes: Flow<List<RecipeEntity>> = recipeDao.getAllRecipes()

    suspend fun insertRecipe(recipe: RecipeEntity): Long {
        return recipeDao.insertRecipe(recipe)
    }

    suspend fun insertRecipes(recipes: List<RecipeEntity>) {
        recipeDao.insertRecipes(recipes)
    }

    suspend fun updateRecipe(recipe: RecipeEntity) {
        recipeDao.updateRecipe(recipe)
    }


    suspend fun getRecipeByApiId(apiId: String): RecipeEntity? {
        return recipeDao.getRecipeByApiId(apiId)
    }

    suspend fun deleteRecipe(recipe: RecipeEntity) {
        recipeDao.deleteRecipe(recipe)
    }

    suspend fun getRecipeById(id: Long): RecipeEntity? {
        return recipeDao.getRecipeById(id)
    }


}