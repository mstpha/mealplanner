package com.example.mealplanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealplanner.data.database.AppDatabase
import com.example.mealplanner.data.entity.ShoppingListEntity
import com.example.mealplanner.data.repository.ShoppingListRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ShoppingListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ShoppingListRepository
    val allShoppingItems: StateFlow<List<ShoppingListEntity>>

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        val shoppingListDao = AppDatabase.getDatabase(application).shoppingListDao()
        repository = ShoppingListRepository(shoppingListDao)
        allShoppingItems = repository.allShoppingItems.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun insertShoppingItem(item: ShoppingListEntity) {
        viewModelScope.launch {
            repository.insertShoppingItem(item)
        }
    }

    fun updateShoppingItem(item: ShoppingListEntity) {
        viewModelScope.launch {
            repository.updateShoppingItem(item)
        }
    }

    fun deleteShoppingItem(item: ShoppingListEntity) {
        viewModelScope.launch {
            repository.deleteShoppingItem(item)
        }
    }

    fun deletePurchasedItems() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.deletePurchasedItems()
            } finally {
                _isLoading.value = false
            }
        }
    }
}