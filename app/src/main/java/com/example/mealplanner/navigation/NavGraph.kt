package com.example.mealplanner.navigation

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mealplanner.R
import com.example.mealplanner.screens.AddRecipe
import com.example.mealplanner.viewmodel.RecipeViewModel
import com.mealplanner.screens.Home
import com.mealplanner.screens.RecipeInfo
import com.mealplanner.screens.ShoppingList
import com.mealplanner.screens.WeekPlan

enum class AppScreen(
    @StringRes val title: Int,
    val icon: ImageVector
) {
    Home(title = R.string.screen_2, icon = Icons.Default.Home),
    AddRecipe(title = R.string.screen_1, icon = Icons.Default.Add),
    RecipeInfo(title = R.string.screen_3, icon = Icons.Default.Info),
    ShoppingList(title = R.string.screen_4, icon = Icons.Default.ShoppingCart),
    WeekPlan(title = R.string.screen_5, icon = Icons.Default.DateRange)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    currentScreen: AppScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title), color = Color.White) },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = Color.Black
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button),
                        tint = Color.White
                    )
                }
            }
        }
    )
}

@Composable
fun BottomNavigationBar(
    currentDestination: NavDestination?,
    onTabSelected: (AppScreen) -> Unit
) {
    NavigationBar(
        containerColor = Color.Black,
        contentColor = Color.White
    ) {
        // Home Tab
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.route == AppScreen.Home.name } == true,
            onClick = { onTabSelected(AppScreen.Home) },
            icon = {
                Icon(
                    imageVector = AppScreen.Home.icon,
                    contentDescription = stringResource(AppScreen.Home.title)
                )
            },
            label = { Text(stringResource(AppScreen.Home.title)) },
            alwaysShowLabel = true
        )

        // Week Plan Tab
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.route == AppScreen.WeekPlan.name } == true,
            onClick = { onTabSelected(AppScreen.WeekPlan) },
            icon = {
                Icon(
                    imageVector = AppScreen.WeekPlan.icon,
                    contentDescription = stringResource(AppScreen.WeekPlan.title)
                )
            },
            label = { Text(stringResource(AppScreen.WeekPlan.title)) },
            alwaysShowLabel = true
        )

        // Shopping List Tab
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.route == AppScreen.ShoppingList.name } == true,
            onClick = { onTabSelected(AppScreen.ShoppingList) },
            icon = {
                Icon(
                    imageVector = AppScreen.ShoppingList.icon,
                    contentDescription = stringResource(AppScreen.ShoppingList.title)
                )
            },
            label = { Text(stringResource(AppScreen.ShoppingList.title)) },
            alwaysShowLabel = true
        )
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: AppScreen.Home.name
    val currentScreen = when {
        route?.startsWith(AppScreen.RecipeInfo.name) == true -> AppScreen.RecipeInfo
        route == AppScreen.Home.name -> AppScreen.Home
        route == AppScreen.AddRecipe.name -> AppScreen.AddRecipe
        route == AppScreen.ShoppingList.name -> AppScreen.ShoppingList
        route == AppScreen.WeekPlan.name -> AppScreen.WeekPlan
        else -> AppScreen.Home
    }

    // Get current destination for bottom navigation
    val currentDestination = navController.currentDestination

    // Shared ViewModel across screens
    val recipeViewModel: RecipeViewModel = viewModel()

    Scaffold(
        topBar = {
            AppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() }
            )
        },
        bottomBar = {
            // Show bottom navigation only for main screens (not for AddRecipe or RecipeInfo)
            when (currentScreen) {
                AppScreen.Home, AppScreen.ShoppingList, AppScreen.WeekPlan -> {
                    BottomNavigationBar(
                        currentDestination = currentDestination,
                        onTabSelected = { screen ->
                            navController.navigate(screen.name) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                // on the back stack as users select items
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination when
                                // reselecting the same item
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }
                else -> {
                    // Hide bottom navigation for other screens
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppScreen.Home.name,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(route = AppScreen.Home.name) {
                Home(
                    viewModel = recipeViewModel,
                    onAddRecipeClick = {
                        navController.navigate(AppScreen.AddRecipe.name)
                    },
                    onRecipeClick = { recipe ->
                        navController.navigate("${AppScreen.RecipeInfo.name}/${recipe.id}")
                    }
                )
            }

            composable(route = AppScreen.AddRecipe.name) {
                AddRecipe(
                    viewModel = recipeViewModel,
                    onRecipeSaved = {
                        // Navigate back to home after saving
                        navController.popBackStack()
                    }
                )
            }

            composable(route = "${AppScreen.RecipeInfo.name}/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toLong()
                RecipeInfo(recipeId = id)
            }

            composable(route = AppScreen.ShoppingList.name) {
                ShoppingList()
            }

            composable(route = AppScreen.WeekPlan.name) {
                WeekPlan()
            }
        }
    }
}