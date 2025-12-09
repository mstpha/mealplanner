package com.example.mealplanner.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MealPlanWithRecipe(
    @Embedded val mealPlan: MealPlanEntity,
    @Relation(
        parentColumn = "recipeId",
        entityColumn = "id"
    )
    val recipe: RecipeEntity
)