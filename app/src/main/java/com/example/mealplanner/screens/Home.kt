package com.mealplanner.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import android.util.Log
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mealplanner.data.entity.RecipeEntity
import com.example.mealplanner.viewmodel.RecipeViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    modifier: Modifier = Modifier,
    onAddRecipeClick: () -> Unit = {},
    onRecipeClick: (RecipeEntity) -> Unit = {},
    viewModel: RecipeViewModel = viewModel(),
    initialMealFilter: String? = null
) {
    val recipes by viewModel.allRecipes.collectAsState()
    val apiRecipes by viewModel.apiRecipes.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("My Recipes", "Browse Recipes")

    var searchQuery by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedMealFilter by remember { mutableStateOf(initialMealFilter ?: "All") }
    val mealFilters = listOf("All", "Breakfast", "Lunch", "Dinner")

    val filteredRecipes = recipes
        .filter { recipe ->
            val matchesSearch = searchQuery.isEmpty() ||
                    recipe.name.contains(searchQuery, ignoreCase = true) ||
                    recipe.ingredients.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesMeal = selectedMealFilter == "All" ||
                    recipe.mealTime.equals(selectedMealFilter, ignoreCase = true)

            matchesSearch && matchesMeal
        }

    val filteredApiRecipes = apiRecipes
        .filter { recipe ->
            val matchesSearch = searchQuery.isEmpty() ||
                    recipe.name.contains(searchQuery, ignoreCase = true) ||
                    recipe.ingredients.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesMeal = selectedMealFilter == "All" ||
                    recipe.mealTime.equals(selectedMealFilter, ignoreCase = true)

            matchesSearch && matchesMeal
        }

    val paginatedRecipes = viewModel.getPaginatedRecipesFiltered(filteredRecipes, currentPage, 8)
    val totalPages = viewModel.getTotalPagesFiltered(filteredRecipes, 8)

    val paginatedApiRecipes = viewModel.getPaginatedRecipesFiltered(filteredApiRecipes, currentPage, 8)
    val apiTotalPages = viewModel.getTotalPagesFiltered(filteredApiRecipes, 8)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Add Recipe Button
            Button(
                onClick = onAddRecipeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Recipe",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Recipe",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.setPage(0)
                },
                modifier = Modifier
                    .fillMaxWidth(),
                placeholder = {
                    Text("Search recipes or ingredients...", fontSize = 14.sp)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.Gray
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            viewModel.setPage(0)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = Color.Gray
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.LightGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color.Black
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            viewModel.setPage(0)
                        },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Meal Type Filter Buttons
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mealFilters.size) { index ->
                    val filter = mealFilters[index]
                    FilterChip(
                        selected = selectedMealFilter == filter,
                        onClick = {
                            selectedMealFilter = filter
                            viewModel.setPage(0)
                        },
                        label = {
                            Text(
                                text = filter,
                                fontSize = 14.sp,
                                fontWeight = if (selectedMealFilter == filter) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.Black,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFF5F5F5),
                            labelColor = Color.Black
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Error message
            errorMessage?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Text(
                        text = error,
                        color = Color(0xFFD32F2F),
                        modifier = Modifier.padding(12.dp),
                        fontSize = 14.sp
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Black)
                }
            } else {
                when (selectedTab) {
                    0 -> {
                        // My Recipes Tab
                        if (filteredRecipes.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        searchQuery.isNotEmpty() -> "No recipes match your search."
                                        selectedMealFilter != "All" -> "No $selectedMealFilter recipes found."
                                        else -> "No recipes yet. Add your first recipe!"
                                    },
                                    fontSize = 16.sp,
                                    color = Color.Gray
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(paginatedRecipes) { recipe ->
                                    RecipeCard(
                                        recipe = recipe,
                                        onClick = { onRecipeClick(recipe) },
                                        onImport = null,
                                        selectedTab = selectedTab
                                    )
                                }
                            }

                            if (totalPages > 1) {
                                PaginationControls(
                                    currentPage = currentPage,
                                    totalPages = totalPages,
                                    onPageChange = { viewModel.setPage(it) }
                                )
                            }
                        }
                    }
                    1 -> {
                        // Browse API Recipes Tab
                        if (filteredApiRecipes.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = when {
                                            searchQuery.isNotEmpty() -> "No recipes match your search."
                                            selectedMealFilter != "All" -> "No $selectedMealFilter recipes found."
                                            else -> "No recipes loaded"
                                        },
                                        fontSize = 16.sp,
                                        color = Color.Gray
                                    )
                                    if (selectedMealFilter == "All" && searchQuery.isEmpty()) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(
                                            onClick = { viewModel.fetchApiRecipes() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.Black
                                            )
                                        ) {
                                            Text("Retry", color = Color.White)
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(paginatedApiRecipes) { recipe ->
                                    RecipeCard(
                                        recipe = recipe,
                                        onClick = { onRecipeClick(recipe) },
                                        onImport = {
                                            scope.launch {
                                                val wasImported = viewModel.importApiRecipe(recipe)
                                                val message = if (wasImported) {
                                                    "Recipe imported"
                                                } else {
                                                    "Recipe already imported"
                                                }
                                                snackbarHostState.showSnackbar(message)
                                            }
                                        },
                                        selectedTab = selectedTab
                                    )
                                }
                            }

                            if (apiTotalPages > 1) {
                                PaginationControls(
                                    currentPage = currentPage,
                                    totalPages = apiTotalPages,
                                    onPageChange = { viewModel.setPage(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeCard(
    recipe: RecipeEntity,
    onClick: () -> Unit,
    onImport: (() -> Unit)?,
    selectedTab: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F5F5)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            recipe.imageUrl?.let { imageUrl ->
                AsyncImage(
                    model = if (imageUrl.startsWith("http")){
                        imageUrl
                    } else{
                        File(imageUrl)
                    },
                    contentDescription = recipe.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = recipe.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black
                    ) {
                        Text(
                            text = recipe.mealTime,
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${recipe.ingredients.size} ingredients",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                if (selectedTab == 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check Recipe Info", color = Color.White, fontSize = 14.sp)
                    }
                }
                if (recipe.isFromApi && onImport != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onImport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Import to My Recipes", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PaginationControls(
    currentPage: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = { onPageChange(currentPage - 1) },
            enabled = currentPage > 0,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                disabledContainerColor = Color.LightGray
            )
        ) {
            Text("Previous", color = Color.White)
        }

        Text(
            text = "Page ${currentPage + 1} of $totalPages",
            fontSize = 14.sp,
            color = Color.Black
        )

        Button(
            onClick = { onPageChange(currentPage + 1) },
            enabled = currentPage < totalPages - 1,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                disabledContainerColor = Color.LightGray
            )
        ) {
            Text("Next", color = Color.White)
        }
    }
}