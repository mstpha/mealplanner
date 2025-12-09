package com.example.mealplanner.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.mealplanner.data.converters.Converters

@Entity(tableName = "recipes")
@TypeConverters(Converters::class)
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val mealTime: String, // Breakfast, Lunch, Dinner
    val ingredients: List<String>,
    val isFromApi: Boolean = false,
    val apiId: String? = null,
    val imageUrl: String? = null,
    val instructions: String? = null
)