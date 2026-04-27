package com.build.nutriai.ui.workout

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
fun WorkoutScreen(
    planResource: Resource<String>?,
    onGenerate: () -> Unit,
    onBackToHome: () -> Unit = {}
) {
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
                        Icon(imageVector = Icons.Rounded.FitnessCenter, contentDescription = null, tint = PrimaryPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Workout Plan",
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
            item { WeeklyWorkoutHeader(onGenerate, isLoading = planResource is Resource.Loading) }
            
            when (planResource) {
                is Resource.Success -> {
                    item { AIWorkoutResult(planResource.data ?: "") }
                }
                is Resource.Error -> {
                    item { WorkoutErrorCard(planResource.message ?: "Unknown Error") }
                }
                is Resource.Loading -> {
                    item { WorkoutLoadingCard() }
                }
                null -> {
                    item { EmptyWorkoutPlaceholder() }
                }
            }
        }
    }
}

@Composable
fun WorkoutLoadingCard() {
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
            Text(text = "AI is designing your routine...", color = TextSecondary, fontSize = 14.sp)
        }
    }
}

@Composable
fun WorkoutErrorCard(message: String) {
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
fun EmptyWorkoutPlaceholder() {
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
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No workout plan generated. Tap below to create your AI plan.",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun WeeklyWorkoutHeader(onGenerate: () -> Unit, isLoading: Boolean = false) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Weekly Workout Plan",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        IconButton(
            onClick = {
                if (!isLoading) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundManager.playClick(context)
                    onGenerate()
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .size(36.dp)
                .background(
                    if (isLoading) PrimaryPurple.copy(alpha = 0.5f) else PrimaryPurple, 
                    RoundedCornerShape(10.dp)
                )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun AIWorkoutResult(planText: String) {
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

@Composable
fun WorkoutRoutineCard(
    dayId: String,
    title: String,
    duration: String,
    calories: String,
    exercises: List<Exercise>,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { onToggle() }
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(InputBackground, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = dayId, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Rounded.Timer, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = duration, color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(imageVector = Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "~$calories", color = TextSecondary, fontSize = 12.sp)
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.scale(if (isExpanded) -1f else 1f)
                )
            }

            AnimatedVisibility(visible = isExpanded && exercises.isNotEmpty()) {
                Column {
                    Spacer(modifier = Modifier.height(20.dp))
                    exercises.forEach { exercise ->
                        ExerciseItem(exercise)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseItem(exercise: Exercise) {
    Surface(
        color = InputBackground,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(CardBackground, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = exercise.icon, contentDescription = null, tint = PrimaryPurple)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = exercise.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row {
                    ExerciseInfoTag(exercise.sets)
                    Spacer(modifier = Modifier.width(8.dp))
                    ExerciseInfoTag(exercise.reps)
                    Spacer(modifier = Modifier.width(8.dp))
                    ExerciseInfoTag(exercise.rest, color = WarningOrange)
                }
            }
            TextButton(
                onClick = { },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Watch", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ExerciseInfoTag(text: String, color: Color = PrimaryPurple) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

data class Exercise(
    val name: String,
    val sets: String,
    val reps: String,
    val rest: String,
    val icon: ImageVector
)


@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun WorkoutScreenPreview() {
    NutriAITheme {
        WorkoutScreen(planResource = Resource.Success("Push ups: 3 sets"), onGenerate = {})
    }
}
