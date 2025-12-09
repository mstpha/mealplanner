package com.example.mealplanner.data.dao

import androidx.room.*
import com.example.mealplanner.data.entity.MealPlanEntity
import com.example.mealplanner.data.entity.MealPlanWithRecipe
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {
    @Transaction
    @Query("SELECT * FROM meal_plans ORDER BY dayOfWeek, mealTime")
    fun getAllMealPlansWithRecipes(): Flow<List<MealPlanWithRecipe>>

    @Query("SELECT * FROM meal_plans ORDER BY dayOfWeek, mealTime")
    fun getAllMealPlans(): Flow<List<MealPlanEntity>>

    @Transaction
    @Query("SELECT * FROM meal_plans WHERE dayOfWeek = :day ORDER BY mealTime")
    fun getMealPlansByDayWithRecipes(day: String): Flow<List<MealPlanWithRecipe>>

    @Query("SELECT * FROM meal_plans WHERE dayOfWeek = :day ORDER BY mealTime")
    fun getMealPlansByDay(day: String): Flow<List<MealPlanEntity>>

    @Query("SELECT * FROM meal_plans WHERE dayOfWeek = :day AND mealTime = :mealTime")
    suspend fun getMealPlanByDayAndMealTime(day: String, mealTime: String): MealPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(mealPlan: MealPlanEntity): Long

    @Update
    suspend fun updateMealPlan(mealPlan: MealPlanEntity)

    @Delete
    suspend fun deleteMealPlan(mealPlan: MealPlanEntity)

    @Query("DELETE FROM meal_plans WHERE dayOfWeek = :day")
    suspend fun deleteMealPlansByDay(day: String)
}