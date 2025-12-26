package com.example.mealplanner.data.repository

import com.example.mealplanner.data.dao.MealPlanDao
import com.example.mealplanner.data.dao.ShoppingListDao
import com.example.mealplanner.data.entity.MealPlanEntity
import com.example.mealplanner.data.entity.MealPlanWithRecipe
import com.example.mealplanner.data.entity.ShoppingListEntity
import kotlinx.coroutines.flow.Flow

class MealPlanRepository(
    private val mealPlanDao: MealPlanDao,
    private val shoppingListDao: ShoppingListDao,
    val recipeRepository: RecipeRepository
) {

    val allMealPlans: Flow<List<MealPlanWithRecipe>> = mealPlanDao.getAllMealPlansWithRecipes()

    suspend fun insertMealPlan(
        mealPlan: MealPlanEntity,
        recipeName: String,
        recipeMealTime: String
    ): Long {
        val mealPlanId = mealPlanDao.insertMealPlan(mealPlan)

        val recipe = recipeRepository.getRecipeById(mealPlan.recipeId)
        recipe?.let {
            val shoppingItems = it.ingredients.map { ingredient ->
                ShoppingListEntity(
                    mealPlanId = mealPlanId,
                    ingredient = ingredient,
                    isPurchased = false,
                    dayOfWeek = mealPlan.dayOfWeek,
                    recipeName = recipeName,
                    mealTime = recipeMealTime
                )
            }
            shoppingListDao.insertShoppingItems(shoppingItems)
        }

        return mealPlanId
    }

    suspend fun deleteMealPlan(mealPlan: MealPlanEntity) {
        mealPlanDao.deleteMealPlan(mealPlan)
    }


    suspend fun getMealPlanByDayAndMealTime(day: String, mealTime: String): MealPlanEntity? {
        return mealPlanDao.getMealPlanByDayAndMealTime(day, mealTime)
    }
}