package com.example.mealplanner.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.mealplanner.data.entity.RecipeEntity
import com.example.mealplanner.viewmodel.RecipeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditRecipe(
    modifier: Modifier = Modifier.background(Color.White),
    recipeId: Long?,
    onRecipeUpdated: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    viewModel: RecipeViewModel = viewModel()
) {
    var recipe by remember { mutableStateOf<RecipeEntity?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    var recipeName by remember { mutableStateOf("") }
    var selectedMealTime by remember { mutableStateOf("Breakfast") }
    var currentIngredient by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf(listOf<String>()) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var showSuccessSnackbar by remember { mutableStateOf(false) }

    val mealTimes = listOf("Breakfast", "Lunch", "Dinner")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // Load recipe data
    LaunchedEffect(recipeId) {
        if (recipeId != null) {
            scope.launch {
                recipe = viewModel.getRecipeById(recipeId)
                recipe?.let {
                    recipeName = it.name
                    selectedMealTime = it.mealTime
                    ingredients = it.ingredients
                    imageUri = it.imageUrl?.let { url -> Uri.parse(url) }
                }
                isLoading = false
            }
        }
    }

    LaunchedEffect(showSuccessSnackbar) {
        if (showSuccessSnackbar) {
            snackbarHostState.showSnackbar(
                message = "Recipe updated successfully!",
                duration = SnackbarDuration.Short
            )
            showSuccessSnackbar = false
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
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                // Image Selection Section
                Text(
                    text = "Recipe Image",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = Color.Black
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(
                            width = 2.dp,
                            color = Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(imageUri),
                            contentDescription = "Selected recipe image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Remove image button
                        IconButton(
                            onClick = { imageUri = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove image",
                                tint = Color.White
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add photo",
                                modifier = Modifier.size(48.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap to add image",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = recipeName,
                    onValueChange = { recipeName = it },
                    label = { Text("Recipe Name", color = Color.Black) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedMealTime,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Meal Time", color = Color.Black) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        mealTimes.forEach { mealTime ->
                            DropdownMenuItem(
                                onClick = {
                                    selectedMealTime = mealTime
                                    expanded = false
                                },
                                text = {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(
                                                width = 1.dp,
                                                color = Color.Gray,
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF1F1F1F)
                                    ) {
                                        Text(
                                            text = mealTime,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ingredients",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = Color.Black
                )

                if (ingredients.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ingredients.forEach { ingredient ->
                            IngredientChipEdit(
                                ingredient = ingredient,
                                onRemove = {
                                    ingredients = ingredients.filter { it != ingredient }
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = currentIngredient,
                    onValueChange = { value ->
                        currentIngredient = value
                        if (value.endsWith(",")) {
                            val ingredient = value.dropLast(1).trim()
                            if (ingredient.trim().replace(",", "").isNotEmpty()) {
                                ingredients = ingredients + ingredient
                                currentIngredient = ""
                            } else {
                                currentIngredient = ""
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    label = { Text("Add ingredient (type comma to add)", color = Color.Black) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g., flour, sugar, eggs", color = Color.Black) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val ingredient = currentIngredient.trim()
                        if (currentIngredient.trim().replace(",", "").isNotEmpty()) {
                            ingredients = ingredients + ingredient
                            currentIngredient = ""
                        } else {
                            currentIngredient = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.LightGray
                    ),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Add Ingredient", color = Color.White)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Update Recipe Button
                Button(
                    onClick = {
                        scope.launch {
                            val updatedRecipe = recipe!!.copy(
                                name = recipeName,
                                mealTime = selectedMealTime,
                                ingredients = ingredients,
                                imageUrl = imageUri?.toString()
                            )

                            viewModel.updateRecipe(updatedRecipe)
                            showSuccessSnackbar = true
                            onRecipeUpdated()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.LightGray
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = recipeName.isNotEmpty() && ingredients.isNotEmpty()
                ) {
                    Text("Update Recipe", fontSize = 16.sp, color = Color.White)
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun IngredientChipEdit(
    ingredient: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.Black
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ingredient,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove ingredient",
                    modifier = Modifier.size(16.dp),
                    tint = Color.White
                )
            }
        }
    }
}