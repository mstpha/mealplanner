package com.mealplanner.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mealplanner.data.entity.ShoppingListEntity
import com.example.mealplanner.viewmodel.ShoppingListViewModel
import kotlinx.coroutines.launch

@Composable
fun ShoppingList(
    modifier: Modifier = Modifier,
    shoppingListViewModel: ShoppingListViewModel = viewModel()
) {
    val shoppingItems by shoppingListViewModel.allShoppingItems.collectAsState()
    val isLoading by shoppingListViewModel.isLoading.collectAsState()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showClearDialog by remember { mutableStateOf(false) }
    var filterOption by remember { mutableStateOf("All") }

    // Group items by day
    val groupedItems = when (filterOption) {
        "All" -> shoppingItems.groupBy { it.dayOfWeek }
        "Unpurchased" -> shoppingItems.filter { !it.isPurchased }.groupBy { it.dayOfWeek }
        "Purchased" -> shoppingItems.filter { it.isPurchased }.groupBy { it.dayOfWeek }
        else -> shoppingItems.groupBy { it.dayOfWeek }
    }

    val daysOrder = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val sortedGroupedItems = groupedItems.toSortedMap(compareBy { day ->
        daysOrder.indexOf(day).takeIf { it != -1 } ?: Int.MAX_VALUE
    })

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shopping List",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                IconButton(
                    onClick = { showClearDialog = true },
                    enabled = shoppingItems.any { it.isPurchased }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear purchased",
                        tint = if (shoppingItems.any { it.isPurchased }) Color(0xFFD32F2F) else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterOption == "All",
                    onClick = { filterOption = "All" },
                    label = { Text("All (${shoppingItems.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Black,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = filterOption == "Unpurchased",
                    onClick = { filterOption = "Unpurchased" },
                    label = { Text("To Buy (${shoppingItems.count { !it.isPurchased }})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Black,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = filterOption == "Purchased",
                    onClick = { filterOption = "Purchased" },
                    label = { Text("Bought (${shoppingItems.count { it.isPurchased }})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Black,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Black)
                }
            } else if (shoppingItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Your shopping list is empty",
                            fontSize = 18.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add meals to your week plan to see ingredients here",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    sortedGroupedItems.forEach { (day, items) ->
                        item {
                            DaySection(
                                day = day,
                                items = items,
                                onItemChecked = { item, checked ->
                                    scope.launch {
                                        shoppingListViewModel.updateShoppingItem(
                                            item.copy(isPurchased = checked)
                                        )
                                    }
                                },
                                onItemDeleted = { item ->
                                    scope.launch {
                                        shoppingListViewModel.deleteShoppingItem(item)
                                        snackbarHostState.showSnackbar("Item removed")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Clear Purchased Dialog
        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = { Text("Clear Purchased Items?") },
                text = { Text("This will remove all purchased items from your shopping list.") },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                shoppingListViewModel.deletePurchasedItems()
                                showClearDialog = false
                                snackbarHostState.showSnackbar("Purchased items cleared")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("Clear", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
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

@Composable
fun DaySection(
    day: String,
    items: List<ShoppingListEntity>,
    onItemChecked: (ShoppingListEntity, Boolean) -> Unit,
    onItemDeleted: (ShoppingListEntity) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Day Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            color = Color.Black
        ) {
            Text(
                text = day,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )
        }

        // Items
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                items.forEach { item ->
                    ShoppingItemRow(
                        item = item,
                        onChecked = { onItemChecked(item, it) },
                        onDelete = { onItemDeleted(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun ShoppingItemRow(
    item: ShoppingListEntity,
    onChecked: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = item.isPurchased,
                    onCheckedChange = onChecked,
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color.Black,
                        uncheckedColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.ingredient,
                    fontSize = 16.sp,
                    color = if (item.isPurchased) Color.Gray else Color.Black,
                    textDecoration = if (item.isPurchased) TextDecoration.LineThrough else TextDecoration.None
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete item",
                    tint = Color(0xFFD32F2F),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}