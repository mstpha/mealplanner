package com.example.mealplanner.viewmodel

import android.app.Application
import android.net.Uri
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
import java.io.File
import java.io.FileOutputStream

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


    fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val context = getApplication<Application>().applicationContext
            val inputStream = context.contentResolver.openInputStream(uri)

            // Create a unique filename
            val fileName = "recipe_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, fileName)

            // Copy the image
            inputStream?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    fun deleteImageFromInternalStorage(imagePath: String?) {
        imagePath?.let {
            try {
                val file = File(it)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun insertRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.insertRecipe(recipe)
        }
    }



    fun updateRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.updateRecipe(recipe)
        }
    }

    fun deleteRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            if (recipe.imageUrl?.startsWith("http") == false) {
                deleteImageFromInternalStorage(recipe.imageUrl)
            }
            repository.deleteRecipe(recipe)
        }
    }

    fun setPage(page: Int) {
        _currentPage.value = page
    }

    fun getPaginatedRecipesFiltered(recipes: List<RecipeEntity>, page: Int, pageSize: Int): List<RecipeEntity> {
        val startIndex = page * pageSize
        return recipes.drop(startIndex).take(pageSize)
    }

    fun getTotalPagesFiltered(recipes: List<RecipeEntity>, pageSize: Int): Int {
        return (recipes.size + pageSize - 1) / pageSize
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

    suspend fun importApiRecipe(recipe: RecipeEntity): Boolean {
        val existingRecipe = recipe.apiId?.let {
            repository.getRecipeByApiId(it)
        }

        return if (existingRecipe == null) {
            repository.insertRecipe(recipe.copy(isFromApi = true))
            true
        } else {
            false
        }
    }

    suspend fun getRecipeById(id: Long): RecipeEntity? {
        return repository.getRecipeById(id)
    }
}