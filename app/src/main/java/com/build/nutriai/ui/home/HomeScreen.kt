package com.build.nutriai.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.build.nutriai.ui.theme.*
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.DailyTask
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.viewmodel.MainViewModel
import com.build.nutriai.util.SoundManager
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    mainViewModel: MainViewModel,
    userProfile: UserProfile,
    dailyLog: DailyLog,
    dailyTasks: List<DailyTask> = emptyList(),
    onAddWater: (Int) -> Unit = {},
    onProfileClick: () -> Unit = {},
    completedTask: DailyTask? = null,
    onPopupDismissed: () -> Unit = {}
) {
    val nutritionState by mainViewModel.nutritionState.collectAsStateWithLifecycle()
    var showTaskPopup by remember { mutableStateOf(false) }
    var lastCompletedTask by remember { mutableStateOf<DailyTask?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }
    
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    // Handle Back Press on Home Screen
    BackHandler {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = CardBackground,
            title = { Text("Exit App", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to exit NutriAI?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { 
                    (context as? android.app.Activity)?.finish()
                }) {
                    Text("Yes, Exit", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("No", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    LaunchedEffect(completedTask) {
        if (completedTask != null) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            SoundManager.playSuccess(context)
            lastCompletedTask = completedTask
            showTaskPopup = true
            delay(3500)
            showTaskPopup = false
            onPopupDismissed()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { 
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            SoundManager.playClick(context)
                            onProfileClick() 
                        }) {
                            Icon(Icons.Rounded.AccountCircle, contentDescription = "Profile", tint = TextPrimary)
                        }
                    },
                    title = {
                        Text(
                            text = "NutriAI",
                            color = TextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    },
                    actions = {
                        ScoreBadge(nutritionState.score, nutritionState.scoreCategory)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DarkBackground
                    )
                )
            },
            containerColor = DarkBackground
        ) { innerPadding ->
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(
                    horizontal = 24.dp,
                    vertical = 16.dp
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                item { 
                    LevelXpCard(nutritionState.level, nutritionState.xp)
                }
                item { GreetingCard(userProfile.name, nutritionState.streak) }
                item { DailyCalorieGoalCard(nutritionState.target.calories, dailyLog) }
                item { 
                    WaterIntakeCard(dailyLog.waterIntakeMl) { amount ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundManager.playClick(context)
                        onAddWater(amount)
                    }
                }
                item { WeightProgressRow(userProfile) }
                item { TodayMacrosSection(userProfile, dailyLog) }
                
                if (nutritionState.insights.isNotEmpty()) {
                    item { InsightsSection(nutritionState.insights) }
                }

                if (dailyTasks.isNotEmpty()) {
                    item { 
                        Text(
                            text = "Daily Tasks", 
                            color = TextPrimary, 
                            fontSize = 18.sp, 
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(
                        items = dailyTasks,
                        key = { it.id }
                    ) { task ->
                        DailyTaskItem(task)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showTaskPopup,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            lastCompletedTask?.let { task ->
                TaskCompletionPopup(task)
            }
        }
    }
}

@Composable
fun ScoreBadge(score: Int, category: String) {
    val color = when(category) {
        "Good" -> SuccessGreen
        "Moderate" -> WarningOrange
        else -> ErrorRed
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = Modifier.padding(end = 16.dp)
    ) {
        Text(
            text = "Score: $score",
            color = color,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun InsightsSection(insights: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Smart Insights", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        insights.forEach { insight ->
            Surface(
                color = InputBackground.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = insight, color = TextPrimary, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun DailyTaskItem(task: DailyTask) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = when (task.type) {
                "WATER" -> Icons.Rounded.WaterDrop
                "PROTEIN" -> Icons.Rounded.Restaurant
                "CALORIES" -> Icons.Rounded.LocalFireDepartment
                else -> Icons.Rounded.CheckCircle
            }
            Box(
                modifier = Modifier.size(40.dp).background(
                    if (task.isCompleted) SuccessGreen.copy(alpha = 0.2f) else InputBackground, 
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, 
                    tint = if (task.isCompleted) SuccessGreen else TextSecondary,
                    modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, 
                    color = if (task.isCompleted) TextSecondary else TextPrimary,
                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null)
                Text(text = task.description, color = TextSecondary.copy(alpha = 0.7f), fontSize = 12.sp)
            }
            if (task.isCompleted) Icon(Icons.Rounded.Check, contentDescription = null, tint = SuccessGreen)
        }
    }
}

@Composable
fun TaskCompletionPopup(task: DailyTask) {
    var isStruckOut by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(600)
        isStruckOut = true
    }
    Surface(
        color = CardBackground.copy(alpha = 0.95f),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = Modifier.fillMaxWidth().shadow(20.dp, spotColor = PrimaryPurple, shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .border(width = 2.dp, brush = Brush.verticalGradient(listOf(AccentPurple, Color.Transparent)), shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
    ) {
        Column(modifier = Modifier.padding(32.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(64.dp).background(PrimaryPurple.copy(alpha = 0.1f), CircleShape).border(1.dp, PrimaryPurple.copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "GOAL ACHIEVED", color = AccentPurple, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = task.title, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
                textDecoration = if (isStruckOut) TextDecoration.LineThrough else null)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "+1 Streak Point Added! 🔥", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LevelXpCard(level: String, xp: Int) {
    Surface(
        color = PrimaryPurple.copy(alpha = 0.1f),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Rank: $level", color = PrimaryPurple, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text(text = "$xp XP", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
fun GreetingCard(name: String, streak: Int) {
    val displayName = if (name.isBlank()) "User" else name
    Surface(color = CardBackground, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Hello, $displayName", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "💪", fontSize = 20.sp)
                }
                Text(text = "Let's crush your goals today!", color = TextSecondary, fontSize = 14.sp)
            }
            Box(modifier = Modifier.background(InputBackground, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🔥", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "$streak", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DailyCalorieGoalCard(goal: Int, log: DailyLog) {
    val remaining = (goal - log.caloriesConsumed).coerceAtLeast(0)
    val progress = if (goal > 0) log.caloriesConsumed.toFloat() / goal else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(1000), label = "CalProgress")
    Surface(color = CardBackground, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { animatedProgress }, modifier = Modifier.size(80.dp), color = PrimaryPurple, trackColor = InputBackground, strokeWidth = 8.dp, strokeCap = androidx.compose.ui.graphics.StrokeCap.Round)
                Text(text = "${log.caloriesConsumed}", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(24.dp))
            Column {
                Text(text = "Daily Calories", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = PrimaryPurple, trackColor = InputBackground, strokeCap = androidx.compose.ui.graphics.StrokeCap.Round)
                Text(text = "$remaining kcal left", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun WeightProgressRow(user: UserProfile) {
    val toLose = (user.weight - user.targetWeight).coerceAtLeast(0f)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        WeightCard("Current", "${user.weight} kg", Icons.Rounded.Scale, Modifier.weight(1f))
        WeightCard("Target", "${user.targetWeight} kg", Icons.Rounded.AdsClick, Modifier.weight(1f))
    }
}

@Composable
fun WeightCard(label: String, value: String, icon: ImageVector, modifier: Modifier) {
    Surface(color = CardBackground, shape = RoundedCornerShape(24.dp), modifier = modifier.animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.size(32.dp).background(InputBackground, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = label, color = TextSecondary, fontSize = 12.sp)
            Text(text = value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TodayMacrosSection(user: UserProfile, log: DailyLog) {
    Column {
        Text(text = "Macros", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        MacroRow("Protein", log.proteinConsumed, user.proteinGoal, PrimaryPurple)
        MacroRow("Carbs", log.carbsConsumed, user.carbsGoal, SuccessGreen)
        MacroRow("Fats", log.fatConsumed, user.fatGoal, WarningOrange)
    }
}

@Composable
fun WaterIntakeCard(currentMl: Int, onAddWater: (Int) -> Unit) {
    val goalMl = 2500
    val progress = (currentMl.toFloat() / goalMl).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "WaterProgress")
    
    Surface(color = CardBackground, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(text = "Hydration Status", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "$currentMl / $goalMl ml", color = TextSecondary, fontSize = 12.sp)
                }
                Icon(imageVector = Icons.Rounded.WaterDrop, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(28.dp))
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Modern Water "Graph" / Progress
            Box(modifier = Modifier.fillMaxWidth().height(12.dp).background(InputBackground, CircleShape)) {
                Box(modifier = Modifier.fillMaxWidth(animatedProgress).fillMaxHeight().background(
                    Brush.horizontalGradient(listOf(PrimaryPurple, AccentPurple)),
                    CircleShape
                ))
            }
            
            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WaterButton("+250ml", Modifier.weight(1f)) { onAddWater(250) }
                WaterButton("+500ml", Modifier.weight(1f)) { onAddWater(500) }
            }
        }
    }
}

@Composable
fun WaterButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(40.dp), shape = RoundedCornerShape(12.dp)) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MacroRow(label: String, consumed: Int, goal: Int, color: Color) {
    val progress = if (goal > 0) consumed.toFloat() / goal else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, label = label)
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, color = TextSecondary, fontSize = 13.sp)
            Text(text = "$consumed/${goal}g", color = TextSecondary, fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = color, trackColor = InputBackground)
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    NutriAITheme {
        // Mock data for preview
    }
}
