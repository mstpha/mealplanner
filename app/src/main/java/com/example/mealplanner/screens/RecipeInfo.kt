package com.mealplanner.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mealplanner.data.entity.RecipeEntity
import com.example.mealplanner.viewmodel.RecipeViewModel
import com.example.mealplanner.viewmodel.MealPlanViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeInfo(
    modifier: Modifier = Modifier,
    recipeId: Long?,
    onNavigateBack: () -> Unit = {},
    onNavigateToWeekPlan: () -> Unit = {},
    onNavigateToEdit: (Long) -> Unit = {},
    recipeViewModel: RecipeViewModel = viewModel(),
    mealPlanViewModel: MealPlanViewModel = viewModel()
) {
    var recipe by remember { mutableStateOf<RecipeEntity?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddToMealPlanDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(recipeId) {
        if (recipeId != null) {
            scope.launch {
                recipe = recipeViewModel.getRecipeById(recipeId)
                isLoading = false
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.Black
            )
        } else if (recipe == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Recipe not found",
                    fontSize = 18.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("Go Back", color = Color.White)
                }
            }
        } else {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
            ) {
                // Recipe Image
                recipe?.imageUrl?.let { imageUrl ->
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = recipe?.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Recipe Name
                    Text(
                        text = recipe?.name ?: "",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Meal Time Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black
                    ) {
                        Text(
                            text = recipe?.mealTime ?: "",
                            fontSize = 14.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAddToMealPlanDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Add to Meal Plan", color = Color.White)
                        }

                        if (recipe?.isFromApi == false) {
                            // Edit Button
                            IconButton(
                                onClick = { onNavigateToEdit(recipe!!.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        Color(0xFFE3F2FD),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Recipe",
                                    tint = Color(0xFF1976D2)
                                )
                            }
                        }
                            // Delete Button
                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        Color(0xFFFFEBEE),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Recipe",
                                    tint = Color(0xFFD32F2F)
                                )
                            }

                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Ingredients Section
                    Text(
                        text = "Ingredients",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    recipe?.ingredients?.forEach { ingredient ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = ingredient,
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Instructions Section (if available)
                    recipe?.instructions?.let { instructions ->
                        if (instructions.isNotBlank()) {
                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "Instructions",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = instructions,
                                fontSize = 16.sp,
                                color = Color.Black,
                                lineHeight = 24.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        // Add to Meal Plan Dialog
        if (showAddToMealPlanDialog && recipe != null) {
            AddToMealPlanDialog(
                recipe = recipe!!,
                onDismiss = { showAddToMealPlanDialog = false },
                onConfirm = { day, mealTime, scheduledTime ->
                    scope.launch {
                        mealPlanViewModel.addMealPlan(
                            recipeId = recipe!!.id,
                            dayOfWeek = day,
                            mealTime = mealTime,
                            scheduledTime = scheduledTime,
                            recipeName = recipe!!.name,
                            recipeMealTime = recipe!!.mealTime
                        )
                        showAddToMealPlanDialog = false
                        snackbarHostState.showSnackbar("Added to meal plan!")
                        onNavigateToWeekPlan()
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        if (showDeleteDialog && recipe != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Recipe?") },
                text = { Text("Are you sure you want to delete this recipe? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                recipeViewModel.deleteRecipe(recipe!!)
                                showDeleteDialog = false
                                onNavigateBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD32F2F)
                        )
                    ) {
                        Text("Delete", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel", color = Color.Black)
                    }
                }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToMealPlanDialog(
    recipe: RecipeEntity,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String?) -> Unit
) {
    var selectedDay by remember { mutableStateOf("Monday") }
    var selectedMealTime by remember { mutableStateOf(recipe.mealTime) }
    var scheduledTime by remember { mutableStateOf("") }
    var dayExpanded by remember { mutableStateOf(false) }
    var mealExpanded by remember { mutableStateOf(false) }

    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val mealTimes = listOf("Breakfast", "Lunch", "Dinner")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Meal Plan", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Select when you want to have this meal:", fontSize = 14.sp)

                // Day Dropdown
                ExposedDropdownMenuBox(
                    expanded = dayExpanded,
                    onExpandedChange = { dayExpanded = !dayExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedDay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Day") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = dayExpanded,
                        onDismissRequest = { dayExpanded = false }
                    ) {
                        daysOfWeek.forEach { day ->
                            DropdownMenuItem(
                                text = { Text(day) },
                                onClick = {
                                    selectedDay = day
                                    dayExpanded = false
                                }
                            )
                        }
                    }
                }

                // Meal Time Dropdown
                ExposedDropdownMenuBox(
                    expanded = mealExpanded,
                    onExpandedChange = { mealExpanded = !mealExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedMealTime,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Meal Time") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mealExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = mealExpanded,
                        onDismissRequest = { mealExpanded = false }
                    ) {
                        mealTimes.forEach { meal ->
                            DropdownMenuItem(
                                text = { Text(meal) },
                                onClick = {
                                    selectedMealTime = meal
                                    mealExpanded = false
                                }
                            )
                        }
                    }
                }

                // Scheduled Time
                OutlinedTextField(
                    value = scheduledTime,
                    onValueChange = { scheduledTime = it },
                    label = { Text("Time (HH:mm)") },
                    placeholder = { Text("e.g., 08:00") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        selectedDay,
                        selectedMealTime,
                        scheduledTime.ifBlank { null }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("Add", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Black)
            }
        }
    )
}