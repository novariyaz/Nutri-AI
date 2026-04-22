package com.build.nutriai.ui.home

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.ui.theme.*

import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    dailyLog: DailyLog
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "NutriAI",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item { GreetingCard(userProfile.name, userProfile.streak) }
            item { DailyCalorieGoalCard(userProfile.dailyCalorieGoal, dailyLog) }
            item { WeightProgressRow(userProfile) }
            item { TodayMacrosSection(userProfile, dailyLog) }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun GreetingCard(name: String, streak: Int) {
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
                    Text(text = "Hello, $name", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "💪", fontSize = 18.sp)
                }
                Text(text = "Let's crush your goals today!", color = TextSecondary, fontSize = 13.sp)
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
