package com.example.mealplanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealplanner.data.database.AppDatabase
import com.example.mealplanner.data.entity.MealPlanEntity
import com.example.mealplanner.data.entity.MealPlanWithRecipe
import com.example.mealplanner.data.repository.MealPlanRepository
import com.example.mealplanner.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MealPlanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MealPlanRepository
    val allMealPlans: StateFlow<List<MealPlanWithRecipe>>

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        val database = AppDatabase.getDatabase(application)
        val recipeRepository = RecipeRepository(database.recipeDao())
        repository = MealPlanRepository(
            database.mealPlanDao(),
            database.shoppingListDao(),
            recipeRepository
        )
        allMealPlans = repository.allMealPlans.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun addMealPlan(
        recipeId: Long,
        dayOfWeek: String,
        mealTime: String,
        scheduledTime: String?,
        recipeName: String,
        recipeMealTime: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Check if meal already exists for this day/time
                val existingMeal = repository.getMealPlanByDayAndMealTime(dayOfWeek, mealTime)
                if (existingMeal != null) {
                    repository.deleteMealPlan(existingMeal)
                }

                val mealPlan = MealPlanEntity(
                    recipeId = recipeId,
                    dayOfWeek = dayOfWeek,
                    mealTime = mealTime,
                    scheduledTime = scheduledTime
                )

                // Pass recipe metadata to repository
                repository.insertMealPlan(mealPlan, recipeName, recipeMealTime)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteMealPlan(mealPlan: MealPlanEntity) {
        viewModelScope.launch {
            repository.deleteMealPlan(mealPlan)
        }
    }
}