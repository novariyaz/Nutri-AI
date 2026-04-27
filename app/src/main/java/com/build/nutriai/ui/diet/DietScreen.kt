package com.build.nutriai.ui.diet

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import com.build.nutriai.util.SoundManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.ui.theme.*

import com.build.nutriai.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietScreen(
    planResource: Resource<String>?,
    onGenerate: (duration: String, foodType: String, budget: String) -> Unit,
    onBackToHome: () -> Unit = {}
) {
    var selectedDuration by remember { mutableStateOf("1 Week") }
    var selectedFoodType by remember { mutableStateOf("Both") }
    var budget by remember { mutableStateOf("500") }

    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    
    BackHandler {
        onBackToHome()
    }
    
    LaunchedEffect(planResource) {
        if (planResource is Resource.Success) {
            SoundManager.playAiDone(context)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Rounded.Restaurant, contentDescription = null, tint = PrimaryPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Diet Plan",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 100.dp
            ),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { 
                CustomizePlanCard(
                    duration = selectedDuration,
                    onDurationChange = { selectedDuration = it },
                    foodType = selectedFoodType,
                    onFoodTypeChange = { selectedFoodType = it },
                    budget = budget,
                    onBudgetChange = { budget = it },
                    onGenerate = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundManager.playClick(context)
                        onGenerate(selectedDuration, selectedFoodType, budget) 
                    },
                    isLoading = planResource is Resource.Loading
                ) 
            }

            when (planResource) {
                is Resource.Success -> {
                    item { AIPlanResult(planResource.data ?: "") }
                }
                is Resource.Error -> {
                    item { ErrorCard(planResource.message ?: "Unknown Error") }
                }
                is Resource.Loading -> {
                    item { PlanLoadingCard() }
                }
                null -> {
                    item { EmptyPlanPlaceholder("No diet plan generated. Tap below to create your AI plan.") }
                }
            }
        }
    }
}

@Composable
fun EmptyPlanPlaceholder(message: String) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(InputBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun PlanLoadingCard() {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(color = PrimaryPurple)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "AI is crafting your plan...", color = TextSecondary, fontSize = 14.sp)
        }
    }
}

@Composable
fun ErrorCard(message: String) {
    Surface(
        color = WarningOrange.copy(alpha = 0.1f),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, WarningOrange.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Rounded.Error, contentDescription = null, tint = WarningOrange)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = message, color = TextPrimary, fontSize = 14.sp)
        }
    }
}

@Composable
fun CustomizePlanCard(
    duration: String,
    onDurationChange: (String) -> Unit,
    foodType: String,
    onFoodTypeChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    onGenerate: () -> Unit,
    isLoading: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        label = "ButtonScale"
    )

    var showDurationMenu by remember { mutableStateOf(false) }
    var showFoodTypeMenu by remember { mutableStateOf(false) }

    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Customize Plan",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Duration", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box {
                        Surface(
                            onClick = { showDurationMenu = true },
                            color = InputBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(text = duration, color = TextPrimary, fontSize = 14.sp)
                                Icon(imageVector = Icons.Rounded.ArrowDropDown, contentDescription = null, tint = TextSecondary)
                            }
                        }
                        DropdownMenu(
                            expanded = showDurationMenu,
                            onDismissRequest = { showDurationMenu = false },
                            modifier = Modifier.background(CardBackground)
                        ) {
                            listOf("1 Week", "2 Weeks", "1 Month").forEach {
                                DropdownMenuItem(
                                    text = { Text(it, color = TextPrimary) },
                                    onClick = {
                                        onDurationChange(it)
                                        showDurationMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Food Type", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box {
                        Surface(
                            onClick = { showFoodTypeMenu = true },
                            color = InputBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(text = foodType, color = TextPrimary, fontSize = 14.sp)
                                Icon(imageVector = Icons.Rounded.ArrowDropDown, contentDescription = null, tint = TextSecondary)
                            }
                        }
                        DropdownMenu(
                            expanded = showFoodTypeMenu,
                            onDismissRequest = { showFoodTypeMenu = false },
                            modifier = Modifier.background(CardBackground)
                        ) {
                            listOf("Veg", "Non-Veg", "Both").forEach {
                                DropdownMenuItem(
                                    text = { Text(it, color = TextPrimary) },
                                    onClick = {
                                        onFoodTypeChange(it)
                                        showFoodTypeMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = InputBackground,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(text = "₹", color = PrimaryPurple, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    TextField(
                        value = budget,
                        onValueChange = onBudgetChange,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = PrimaryPurple,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        placeholder = { Text("Budget / day", color = TextSecondary, fontSize = 14.sp) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onGenerate,
                enabled = !isLoading, // Prevent multiple clicks while loading
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .scale(scale)
                    .alpha(if (isLoading) 0.6f else 1f),
                interactionSource = interactionSource,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(listOf(GradientStart, GradientEnd))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Generate AI Plan", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AIPlanResult(planText: String) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Generated Plan", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = planText, color = TextPrimary, fontSize = 14.sp)
        }
    }
}


@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DietScreenPreview() {
    NutriAITheme {
        DietScreen(planResource = Resource.Success("Breakfast: Oats"), onGenerate = { _, _, _ -> })
    }
}
