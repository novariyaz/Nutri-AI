package com.build.nutriai.ui.scan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.data.local.LocalFoodDatabase
import com.build.nutriai.ui.theme.*

@Composable
fun SearchFoodScreen(
    onLogMeal: (Int, Int, Int, Int) -> Unit,
    onBack: () -> Unit,
    onBackToHome: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { LocalFoodDatabase.search(query) }
    var isProcessing by remember { mutableStateOf(false) }
    
    var selectedFood by remember { mutableStateOf<LocalFoodDatabase.FoodItem?>(null) }
    var grams by remember { mutableStateOf(100f) }

    BackHandler {
        onBackToHome()
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(DarkBackground).windowInsetsPadding(WindowInsets.statusBars)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text("Database Search", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    placeholder = { Text("Find foods (Rice, Chicken...)", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = PrimaryPurple) },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    enabled = !isProcessing,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = PrimaryPurple,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                if (isProcessing) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp), color = PrimaryPurple)
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (selectedFood != null) {
                // Grams Slider Section for selected food
                val factor = grams / 100f
                val currentCalories = (selectedFood!!.calories * factor).toInt()
                val currentProtein = (selectedFood!!.protein * factor).toInt()
                val currentCarbs = (selectedFood!!.carbs * factor).toInt()
                val currentFat = (selectedFood!!.fat * factor).toInt()

                Surface(
                    color = CardBackground,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.padding(16.dp).fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(selectedFood!!.name, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("${currentCalories} kcal total", color = PrimaryPurple, fontSize = 16.sp)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(text = "Amount: ${grams.toInt()}g", color = TextSecondary, fontSize = 12.sp)
                        Slider(
                            value = grams,
                            onValueChange = { grams = it },
                            valueRange = 0f..1000f,
                            colors = SliderDefaults.colors(thumbColor = PrimaryPurple, activeTrackColor = PrimaryPurple)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                if (!isProcessing) {
                                    isProcessing = true
                                    onLogMeal(currentCalories, currentProtein, currentCarbs, currentFat)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                        ) {
                            Text("Confirm & Log")
                        }
                        
                        TextButton(onClick = { selectedFood = null }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                            Text("Cancel", color = TextSecondary)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (results.isEmpty() && query.isNotEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Search, null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("No items found for '$query'", color = TextSecondary, textAlign = TextAlign.Center)
                            }
                        }
                    }
                } else if (results.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Start typing to search offline database", color = TextSecondary, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    items(results) { food ->
                        FoodResultItem(food) {
                            selectedFood = food
                            grams = 100f
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodResultItem(food: LocalFoodDatabase.FoodItem, onClick: () -> Unit) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(food.name, color = TextPrimary, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text("${food.category} • ${food.calories} kcal", color = TextSecondary, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroBadge("P: ${food.protein}g", PrimaryPurple)
                MacroBadge("C: ${food.carbs}g", SuccessGreen)
            }
        }
    }
}

@Composable
fun MacroBadge(text: String, color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier.background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
}
