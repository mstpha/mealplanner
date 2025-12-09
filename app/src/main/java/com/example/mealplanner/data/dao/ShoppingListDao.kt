package com.example.mealplanner.data.dao

import androidx.room.*
import com.example.mealplanner.data.entity.ShoppingListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {
    @Query("SELECT * FROM shopping_list ORDER BY dayOfWeek, isPurchased")
    fun getAllShoppingItems(): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_list WHERE dayOfWeek = :day ORDER BY isPurchased")
    fun getShoppingItemsByDay(day: String): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_list WHERE isPurchased = 0")
    fun getUnpurchasedItems(): Flow<List<ShoppingListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingListEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItems(items: List<ShoppingListEntity>)

    @Update
    suspend fun updateShoppingItem(item: ShoppingListEntity)

    @Delete
    suspend fun deleteShoppingItem(item: ShoppingListEntity)

    @Query("DELETE FROM shopping_list WHERE isPurchased = 1")
    suspend fun deletePurchasedItems()

    @Query("DELETE FROM shopping_list WHERE dayOfWeek = :day")
    suspend fun deleteItemsByDay(day: String)
}