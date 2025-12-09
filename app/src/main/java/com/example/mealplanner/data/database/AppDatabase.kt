package com.example.mealplanner.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.mealplanner.data.converters.Converters
import com.example.mealplanner.data.dao.MealPlanDao
import com.example.mealplanner.data.dao.RecipeDao
import com.example.mealplanner.data.dao.ShoppingListDao
import com.example.mealplanner.data.entity.MealPlanEntity
import com.example.mealplanner.data.entity.RecipeEntity
import com.example.mealplanner.data.entity.ShoppingListEntity

@Database(
    entities = [
        RecipeEntity::class,
        MealPlanEntity::class,
        ShoppingListEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun shoppingListDao(): ShoppingListDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meal_planner_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}