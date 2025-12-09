package com.example.mealplanner.data.repository

import com.example.mealplanner.data.dao.MealPlanDao
import com.example.mealplanner.data.dao.ShoppingListDao
import com.example.mealplanner.data.entity.MealPlanEntity
import com.example.mealplanner.data.entity.MealPlanWithRecipe
import com.example.mealplanner.data.entity.RecipeEntity
import com.example.mealplanner.data.entity.ShoppingListEntity
import kotlinx.coroutines.flow.Flow

class MealPlanRepository(
    private val mealPlanDao: MealPlanDao,
    private val shoppingListDao: ShoppingListDao,
    private val recipeRepository: RecipeRepository
) {

    val allMealPlans: Flow<List<MealPlanWithRecipe>> = mealPlanDao.getAllMealPlansWithRecipes()

    suspend fun insertMealPlan(mealPlan: MealPlanEntity): Long {
        val mealPlanId = mealPlanDao.insertMealPlan(mealPlan)

        // Get recipe and add ingredients to shopping list
        val recipe = recipeRepository.getRecipeById(mealPlan.recipeId)
        recipe?.let {
            val shoppingItems = it.ingredients.map { ingredient ->
                ShoppingListEntity(
                    mealPlanId = mealPlanId,
                    ingredient = ingredient,
                    isPurchased = false,
                    dayOfWeek = mealPlan.dayOfWeek
                )
            }
            shoppingListDao.insertShoppingItems(shoppingItems)
        }

        return mealPlanId
    }


    suspend fun deleteMealPlan(mealPlan: MealPlanEntity) {
        mealPlanDao.deleteMealPlan(mealPlan)
        // Shopping list items will be cascade deleted
    }

    fun getMealPlansByDay(day: String): Flow<List<MealPlanWithRecipe>> {
        return mealPlanDao.getMealPlansByDayWithRecipes(day)
    }

    suspend fun getMealPlanByDayAndMealTime(day: String, mealTime: String): MealPlanEntity? {
        return mealPlanDao.getMealPlanByDayAndMealTime(day, mealTime)
    }
}