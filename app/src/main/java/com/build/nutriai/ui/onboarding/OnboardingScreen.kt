package com.build.nutriai.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.ui.theme.*
import com.build.nutriai.ui.components.NutriAITextField
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onComplete: (UserProfile) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    var userProfile by remember { mutableStateOf(UserProfile()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        // Progress Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (index <= pagerState.currentPage) PrimaryPurple else InputBackground)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            userScrollEnabled = false
        ) { page ->
            when (page) {
                0 -> Step1(userProfile) { userProfile = it }
                1 -> Step2(userProfile) { userProfile = it }
                2 -> Step3(userProfile) { userProfile = it }
                3 -> Step4(userProfile) { userProfile = it }
            }
        }

        val isNextEnabled = when (pagerState.currentPage) {
            0 -> {
                userProfile.name.isNotBlank() && userProfile.gender.isNotEmpty() && userProfile.age > 0 && userProfile.height > 0 && userProfile.weight > 0
            }
            1 -> userProfile.goal.isNotEmpty() && userProfile.targetWeight > 0
            2 -> userProfile.activityLevel.isNotEmpty()
            3 -> userProfile.workoutDaysPerWeek > 0
            else -> true
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pagerState.currentPage > 0) {
                TextButton(onClick = {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }) {
                    Text("Back", color = TextSecondary)
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < 3) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onComplete(userProfile)
                    }
                },
                enabled = isNextEnabled,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .height(56.dp)
                        .width(140.dp)
                        .background(
                            brush = if (isNextEnabled) 
                                Brush.linearGradient(listOf(GradientStart, GradientEnd))
                            else 
                                Brush.linearGradient(listOf(CardBackground, CardBackground))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (pagerState.currentPage < 3) "Next" else "Finish",
                        color = if (isNextEnabled) Color.White else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun Step1(profile: UserProfile, onUpdate: (UserProfile) -> Unit) {
    Column {
        Text("Tell us about yourself", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Help us calculate your calorie needs", color = TextSecondary, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(40.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GenderBox("Male", profile.gender == "Male", Modifier.weight(1f)) { onUpdate(profile.copy(gender = "Male")) }
            GenderBox("Female", profile.gender == "Female", Modifier.weight(1f)) { onUpdate(profile.copy(gender = "Female")) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        NutriAITextField(
            value = profile.name,
            onValueChange = { onUpdate(profile.copy(name = it)) },
            label = "Name",
            leadingIcon = Icons.Rounded.Person
        )

        Spacer(modifier = Modifier.height(16.dp))

        NutriAITextField(
            value = if (profile.age > 0) profile.age.toString() else "",
            onValueChange = { 
                val age = it.filter { char -> char.isDigit() }.toIntOrNull() ?: 0
                onUpdate(profile.copy(age = age)) 
            },
            label = "Age",
            leadingIcon = Icons.Rounded.Cake,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                NutriAITextField(
                    value = if (profile.height > 0) profile.height.toString() else "",
                    onValueChange = { 
                        val height = it.filter { char -> char.isDigit() || char == '.' }.toFloatOrNull() ?: 0f
                        onUpdate(profile.copy(height = height)) 
                    },
                    label = "Height (cm)",
                    leadingIcon = Icons.Rounded.Height,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                NutriAITextField(
                    value = if (profile.weight > 0) profile.weight.toString() else "",
                    onValueChange = { 
                        val weight = it.filter { char -> char.isDigit() || char == '.' }.toFloatOrNull() ?: 0f
                        onUpdate(profile.copy(weight = weight)) 
                    },
                    label = "Weight (kg)",
                    leadingIcon = Icons.Rounded.Scale,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        }
    }
}

@Composable
fun GenderBox(label: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) PrimaryPurple.copy(alpha = 0.2f) else CardBackground,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, PrimaryPurple) else null,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(60.dp)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = if (isSelected) PrimaryPurple else TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Step2(profile: UserProfile, onUpdate: (UserProfile) -> Unit) {
    Column {
        Text("What's your goal?", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Select the primary objective", color = TextSecondary, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(40.dp))

        GoalItem("Weight Loss", "Lose body fat and get leaner", Icons.AutoMirrored.Rounded.TrendingDown, profile.goal == "Weight Loss") { onUpdate(profile.copy(goal = "Weight Loss")) }
        Spacer(modifier = Modifier.height(16.dp))
        GoalItem("Maintain Weight", "Keep current weight and optimize health", Icons.AutoMirrored.Rounded.TrendingFlat, profile.goal == "Maintain Weight") { onUpdate(profile.copy(goal = "Maintain Weight")) }
        Spacer(modifier = Modifier.height(16.dp))
        GoalItem("Weight Gain", "Build muscle and increase mass", Icons.AutoMirrored.Rounded.TrendingUp, profile.goal == "Weight Gain") { onUpdate(profile.copy(goal = "Weight Gain")) }
        
        Spacer(modifier = Modifier.height(24.dp))
        NutriAITextField(
            value = if (profile.targetWeight > 0) profile.targetWeight.toString() else "",
            onValueChange = { onUpdate(profile.copy(targetWeight = it.toFloatOrNull() ?: 0f)) },
            label = "Target Weight (kg)",
            leadingIcon = Icons.Rounded.AdsClick,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

@Composable
fun GoalItem(title: String, desc: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) PrimaryPurple.copy(alpha = 0.2f) else CardBackground,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, PrimaryPurple) else null,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(if (isSelected) PrimaryPurple else InputBackground, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = if (isSelected) Color.White else PrimaryPurple)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(desc, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun Step3(profile: UserProfile, onUpdate: (UserProfile) -> Unit) {
    Column {
        Text("Activity & Diet", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Lifestyle and preferences", color = TextSecondary, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(40.dp))

        Text("Activity Level", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
        val levels = listOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active", "Extra Active")
        levels.forEach { level ->
            SelectableChip(level, profile.activityLevel == level) { onUpdate(profile.copy(activityLevel = level)) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Experience Level", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
        val experiences = listOf("Beginner", "Intermediate", "Advanced")
        experiences.forEach { exp ->
            SelectableChip(exp, profile.experienceLevel == exp) { onUpdate(profile.copy(experienceLevel = exp)) }
        }
    }
}

@Composable
fun SelectableChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) PrimaryPurple else CardBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Text(
            label,
            color = if (isSelected) Color.White else TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun Step4(profile: UserProfile, onUpdate: (UserProfile) -> Unit) {
    Column {
        Text("Commitment", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("How often can you workout?", color = TextSecondary, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(40.dp))

        Text("Workout days per week", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (1..7).forEach { day ->
                DayCircle(day, profile.workoutDaysPerWeek == day) { onUpdate(profile.copy(workoutDaysPerWeek = day)) }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        
        Surface(
            color = PrimaryPurple.copy(alpha = 0.1f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PrimaryPurple)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    "We'll use this to build your custom AI workout plan.",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun DayCircle(day: Int, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (isSelected) PrimaryPurple else CardBackground)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(day.toString(), color = if (isSelected) Color.White else TextPrimary, fontWeight = FontWeight.Bold)
    }
}
