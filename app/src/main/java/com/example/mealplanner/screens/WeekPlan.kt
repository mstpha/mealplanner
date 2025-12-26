package com.mealplanner.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mealplanner.data.entity.MealPlanWithRecipe
import com.example.mealplanner.viewmodel.MealPlanViewModel
import com.example.mealplanner.viewmodel.RecipeViewModel
import kotlinx.coroutines.launch

@Composable
fun WeekPlan(
    modifier: Modifier = Modifier,
    onRecipeClick: (Long) -> Unit = {},
    onNavigateToHomeWithFilter: (String) -> Unit = {},
    mealPlanViewModel: MealPlanViewModel = viewModel(),
    recipeViewModel: RecipeViewModel = viewModel()
) {

    val mealPlans by mealPlanViewModel.allMealPlans.collectAsState()
    val isLoading by mealPlanViewModel.isLoading.collectAsState()
    LaunchedEffect(mealPlans) {
        Log.d("WeekPlan", "UI should recompose, mealPlans count: ${mealPlans.size}")
    }
    var selectedDay by remember { mutableStateOf("Monday") }
    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Weekly Meal Plan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                daysOfWeek.forEach { day ->
                    Column {
                        DayChip(
                            day = day,
                            isSelected = day == selectedDay,
                            onClick = { selectedDay = day },
                            hasMeals = mealPlans.any { it.mealPlan.dayOfWeek == day }
                        )

                        if (day == selectedDay) {
                            Spacer(modifier = Modifier.height(12.dp))

                            if (isLoading) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Color.Black)
                                }
                            } else {
                                val dayMealPlans = mealPlans.filter { it.mealPlan.dayOfWeek == day }
                                val breakfastMeal = dayMealPlans.find { it.mealPlan.mealTime == "Breakfast" }
                                val lunchMeal = dayMealPlans.find { it.mealPlan.mealTime == "Lunch" }
                                val dinnerMeal = dayMealPlans.find { it.mealPlan.mealTime == "Dinner" }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Breakfast
                                    MealSlot(
                                        mealTime = "Breakfast",
                                        mealPlanWithRecipe = breakfastMeal,
                                        onRecipeClick = { onRecipeClick(it.recipe.id) },
                                        onDelete = {
                                            scope.launch {
                                                mealPlanViewModel.deleteMealPlan(it.mealPlan)
                                                snackbarHostState.showSnackbar("Meal removed")
                                            }
                                        },
                                        onAddMealClick = { mealTime ->
                                            onNavigateToHomeWithFilter(mealTime)
                                        }
                                    )

                                    // Lunch
                                    MealSlot(
                                        mealTime = "Lunch",
                                        mealPlanWithRecipe = lunchMeal,
                                        onRecipeClick = { onRecipeClick(it.recipe.id) },
                                        onDelete = {
                                            scope.launch {
                                                mealPlanViewModel.deleteMealPlan(it.mealPlan)
                                                snackbarHostState.showSnackbar("Meal removed")
                                            }
                                        },
                                        onAddMealClick = { mealTime ->
                                            onNavigateToHomeWithFilter(mealTime)
                                        }
                                    )

                                    // Dinner
                                    MealSlot(
                                        mealTime = "Dinner",
                                        mealPlanWithRecipe = dinnerMeal,
                                        onRecipeClick = { onRecipeClick(it.recipe.id) },
                                        onDelete = {
                                            scope.launch {
                                                mealPlanViewModel.deleteMealPlan(it.mealPlan)
                                                snackbarHostState.showSnackbar("Meal removed")
                                            }
                                        },
                                        onAddMealClick = { mealTime ->
                                            onNavigateToHomeWithFilter(mealTime)
                                        }
                                    )
                                }

                                if (dayMealPlans.isEmpty()) {
                                    Text(
                                        text = "No meals planned for $day",
                                        fontSize = 16.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun DayChip(
    day: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    hasMeals: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color.Black else Color(0xFFF5F5F5),
        tonalElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = day,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.White else Color.Black
            )

            if (hasMeals) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) Color.White else Color.Black
                ) {
                    Text(
                        text = "●",
                        fontSize = 12.sp,
                        color = if (isSelected) Color.Black else Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MealSlot(
    mealTime: String,
    mealPlanWithRecipe: MealPlanWithRecipe?,
    onRecipeClick: (MealPlanWithRecipe) -> Unit,
    onDelete: (MealPlanWithRecipe) -> Unit,
    onAddMealClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (mealPlanWithRecipe != null) Color(0xFFF5F5F5) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mealTime,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                mealPlanWithRecipe?.mealPlan?.scheduledTime?.let { time ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black
                    ) {
                        Text(
                            text = time,
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (mealPlanWithRecipe != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRecipeClick(mealPlanWithRecipe) },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mealPlanWithRecipe.recipe.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )
                            Text(
                                text = "${mealPlanWithRecipe.recipe.ingredients.size} ingredients",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }

                        IconButton(
                            onClick = { onDelete(mealPlanWithRecipe) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove meal",
                                tint = Color(0xFFD32F2F)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAddMealClick(mealTime) },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = ButtonDefaults.outlinedButtonBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add meal",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No meal planned - Tap to add",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}