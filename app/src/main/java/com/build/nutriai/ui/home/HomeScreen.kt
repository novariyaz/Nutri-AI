package com.build.nutriai.ui.home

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
import com.build.nutriai.ui.theme.*
import com.build.nutriai.util.SoundManager

import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.DailyTask
import com.build.nutriai.data.local.entity.UserProfile
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userProfile: UserProfile,
    dailyLog: DailyLog,
    dailyTasks: List<DailyTask> = emptyList(),
    onAddWater: (Int) -> Unit = {},
    onProfileClick: () -> Unit = {},
    completedTask: DailyTask? = null,
    onPopupDismissed: () -> Unit = {}
) {
    var showTaskPopup by remember { mutableStateOf(false) }
    var lastCompletedTask by remember { mutableStateOf<DailyTask?>(null) }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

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
                        val context = androidx.compose.ui.platform.LocalContext.current
                        IconButton(onClick = { 
                            android.widget.Toast.makeText(context, "No new notifications", android.widget.Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = TextPrimary)
                        }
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
                item { GreetingCard(userProfile.name, userProfile.streak) }
                item { DailyCalorieGoalCard(userProfile.dailyCalorieGoal, dailyLog) }
                item { 
                    val hapticLocal = LocalHapticFeedback.current
                    val contextLocal = LocalContext.current
                    WaterIntakeCard(dailyLog.waterIntakeMl) { amount ->
                        hapticLocal.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundManager.playClick(contextLocal)
                        onAddWater(amount)
                    }
                }
                item { WeightProgressRow(userProfile) }
                item { TodayMacrosSection(userProfile, dailyLog) }
                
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
                        key = { it.id } // Use task ID as unique key
                    ) { task ->
                        DailyTaskItem(task)
                    }
                }
            }
        }

        // Magic Task Completion Popup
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
fun DailyTaskItem(task: DailyTask) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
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
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (task.isCompleted) SuccessGreen.copy(alpha = 0.2f) else InputBackground, 
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon, 
                    contentDescription = null, 
                    tint = if (task.isCompleted) SuccessGreen else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    color = if (task.isCompleted) TextSecondary else TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                )
                Text(
                    text = task.description,
                    color = TextSecondary.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
            
            if (task.isCompleted) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = SuccessGreen)
            }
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
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                spotColor = PrimaryPurple,
                ambientColor = PrimaryPurple,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(AccentPurple, Color.Transparent)
                ),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(PrimaryPurple.copy(alpha = 0.1f), CircleShape)
                    .border(1.dp, PrimaryPurple.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                text = "GOAL ACHIEVED", 
                color = AccentPurple, 
                fontSize = 12.sp, 
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.animateContentSize()
            ) {
                Text(
                    text = task.title,
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textDecoration = if (isStruckOut) TextDecoration.LineThrough else null,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = PrimaryPurple.copy(alpha = 0.5f),
                            blurRadius = if (isStruckOut) 0f else 10f
                        )
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(
                color = PrimaryPurple.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "+1 Streak Point Added", 
                        color = TextPrimary, 
                        fontSize = 14.sp, 
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "🔥", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun GreetingCard(name: String, streak: Int) {
    val displayName = if (name.isBlank()) "User" else name
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Hello, $displayName", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "💪", fontSize = 20.sp)
                }
                Text(text = "Let's crush your goals today!", color = TextSecondary, fontSize = 14.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .background(InputBackground, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🔥", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "$streak", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    modifier = Modifier
                        .background(PrimaryPurple, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun DailyCalorieGoalCard(goal: Int, log: DailyLog) {
    val remaining = (goal - log.caloriesConsumed).coerceAtLeast(0)
    val targetProgress = if (goal > 0) log.caloriesConsumed.toFloat() / goal else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "CalorieProgress"
    )

    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(80.dp),
                    color = PrimaryPurple,
                    trackColor = InputBackground,
                    strokeWidth = 8.dp,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Text(
                    text = "${log.caloriesConsumed}",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "/ $goal",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.offset(y = 14.dp)
                )
            }

            Spacer(modifier = Modifier.width(24.dp))

            Column {
                Text(text = "Daily Calorie Goal", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "TDEE: $goal kcal", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = PrimaryPurple,
                    trackColor = InputBackground,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$remaining kcal remaining", color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun WeightProgressRow(user: UserProfile) {
    val toLose = (user.weight - user.targetWeight).coerceAtLeast(0f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WeightCard("Current", "${user.weight} kg", Icons.Rounded.Scale, Modifier.weight(1f))
        WeightCard("Target", "${user.targetWeight} kg", Icons.Rounded.AdsClick, Modifier.weight(1f))
    }
    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WeightCard("TDEE", "${user.dailyCalorieGoal}", Icons.Rounded.LocalFireDepartment, Modifier.weight(1f))
        WeightCard("To Lose", "${String.format("%.1f", toLose)} kg", Icons.Rounded.TrendingDown, Modifier.weight(1f))
    }
}

@Composable
fun WeightCard(label: String, value: String, icon: ImageVector, modifier: Modifier) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.animateContentSize()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(InputBackground, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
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
        Text(text = "Today's Macros", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        MacroRow("Protein", log.proteinConsumed, user.proteinGoal, PrimaryPurple)
        Spacer(modifier = Modifier.height(12.dp))
        MacroRow("Carbs", log.carbsConsumed, user.carbsGoal, SuccessGreen)
        Spacer(modifier = Modifier.height(12.dp))
        MacroRow("Fats", log.fatConsumed, user.fatGoal, WarningOrange)
    }
}

@Composable
fun WaterIntakeCard(currentMl: Int, onAddWater: (Int) -> Unit) {
    val goalMl = 2500
    val targetProgress = (currentMl.toFloat() / goalMl).coerceAtMost(1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "WaterProgress"
    )

    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Water Intake", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "$currentMl / $goalMl ml", color = TextSecondary, fontSize = 12.sp)
                }
                Icon(imageVector = Icons.Rounded.WaterDrop, contentDescription = null, tint = PrimaryPurple)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = PrimaryPurple,
                trackColor = InputBackground,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WaterButton("+250ml", Modifier.weight(1f)) { onAddWater(250) }
                WaterButton("+500ml", Modifier.weight(1f)) { onAddWater(500) }
            }
        }
    }
}

@Composable
fun WaterButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPurple),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.3f)),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MacroRow(label: String, consumed: Int, goal: Int, color: Color) {
    val targetProgress = if (goal > 0) consumed.toFloat() / goal else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "${label}Progress"
    )
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = TextSecondary, fontSize = 13.sp)
            Text(text = "$consumed/${goal}g", color = TextSecondary, fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = color,
            trackColor = InputBackground,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}


@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun HomeScreenPreview() {
    NutriAITheme {
        HomeScreen(
            userProfile = UserProfile(),
            dailyLog = DailyLog("2023-01-01")
        )
    }
}
