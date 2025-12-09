package com.example.mealplanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealplanner.data.api.RetrofitInstance
import com.example.mealplanner.data.database.AppDatabase
import com.example.mealplanner.data.entity.RecipeEntity
import com.example.mealplanner.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RecipeRepository
    val allRecipes: StateFlow<List<RecipeEntity>>

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _apiRecipes = MutableStateFlow<List<RecipeEntity>>(emptyList())
    val apiRecipes: StateFlow<List<RecipeEntity>> = _apiRecipes

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        val recipeDao = AppDatabase.getDatabase(application).recipeDao()
        repository = RecipeRepository(recipeDao)
        allRecipes = repository.allRecipes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Fetch API recipes on initialization
        fetchApiRecipes()
    }

    fun insertRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.insertRecipe(recipe)
        }
    }

    fun insertRecipes(recipes: List<RecipeEntity>) {
        viewModelScope.launch {
            repository.insertRecipes(recipes)
        }
    }

    fun updateRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.updateRecipe(recipe)
        }
    }

    fun deleteRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.deleteRecipe(recipe)
        }
    }

    fun setPage(page: Int) {
        _currentPage.value = page
    }

    fun setLoading(loading: Boolean) {
        _isLoading.value = loading
    }

    fun getPaginatedRecipes(page: Int, pageSize: Int = 8): List<RecipeEntity> {
        val allRecipesList = allRecipes.value
        val startIndex = page * pageSize
        val endIndex = minOf(startIndex + pageSize, allRecipesList.size)

        return if (startIndex < allRecipesList.size) {
            allRecipesList.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
    }

    fun getTotalPages(pageSize: Int = 8): Int {
        val total = allRecipes.value.size
        return if (total == 0) 1 else (total + pageSize - 1) / pageSize
    }

    fun getPaginatedApiRecipes(page: Int, pageSize: Int = 8): List<RecipeEntity> {
        val apiRecipesList = apiRecipes.value
        val startIndex = page * pageSize
        val endIndex = minOf(startIndex + pageSize, apiRecipesList.size)

        return if (startIndex < apiRecipesList.size) {
            apiRecipesList.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
    }

    fun getApiTotalPages(pageSize: Int = 8): Int {
        val total = apiRecipes.value.size
        return if (total == 0) 1 else (total + pageSize - 1) / pageSize
    }

    fun fetchApiRecipes() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val response = RetrofitInstance.recipeApi.getRecipes(limit = 50)

                val recipes = response.recipes.map { apiRecipe ->
                    RecipeEntity(
                        name = apiRecipe.name,
                        mealTime = when {
                            apiRecipe.mealType.any { it.contains("breakfast", ignoreCase = true) } -> "Breakfast"
                            apiRecipe.mealType.any { it.contains("lunch", ignoreCase = true) } -> "Lunch"
                            apiRecipe.mealType.any { it.contains("dinner", ignoreCase = true) } -> "Dinner"
                            else -> "Dinner" // Default
                        },
                        ingredients = apiRecipe.ingredients,
                        isFromApi = true,
                        apiId = apiRecipe.id.toString(),
                        imageUrl = apiRecipe.image,
                        instructions = apiRecipe.instructions.joinToString("\n")
                    )
                }

                _apiRecipes.value = recipes
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load recipes: ${e.message}"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun importApiRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.insertRecipe(recipe.copy(isFromApi = false))
        }
    }

    suspend fun getRecipeById(id: Long): RecipeEntity? {
        return repository.getRecipeById(id)
    }
}