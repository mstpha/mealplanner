package com.example.mealplanner.data.repository

import com.example.mealplanner.data.dao.ShoppingListDao
import com.example.mealplanner.data.entity.ShoppingListEntity
import kotlinx.coroutines.flow.Flow

class ShoppingListRepository(private val shoppingListDao: ShoppingListDao) {

    val allShoppingItems: Flow<List<ShoppingListEntity>> = shoppingListDao.getAllShoppingItems()


    suspend fun insertShoppingItem(item: ShoppingListEntity): Long {
        return shoppingListDao.insertShoppingItem(item)
    }



    suspend fun updateShoppingItem(item: ShoppingListEntity) {
        shoppingListDao.updateShoppingItem(item)
    }

    suspend fun deleteShoppingItem(item: ShoppingListEntity) {
        shoppingListDao.deleteShoppingItem(item)
    }

    suspend fun deletePurchasedItems() {
        shoppingListDao.deletePurchasedItems()
    }

}