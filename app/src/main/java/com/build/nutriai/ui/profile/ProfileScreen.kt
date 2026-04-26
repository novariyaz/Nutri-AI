package com.build.nutriai.ui.profile

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.ui.components.NutriAITextField
import com.build.nutriai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        EditProfileDialog(
            profile = userProfile,
            onDismiss = { showEditDialog = false },
            onSave = {
                onUpdateProfile(it)
                showEditDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Profile",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { ProfileHeaderCard(userProfile, onEditClick = { showEditDialog = true }) }
            item { BodyMetricsSection(userProfile) }
            item { FitnessProfileSection(userProfile) }
            item { ApiSettingsSection(userProfile, onUpdateProfile) }
            item { NotificationSettingsSection(userProfile, onUpdateProfile) }
        }
    }
}

@Composable
fun ApiSettingsSection(profile: UserProfile, onUpdateProfile: (UserProfile) -> Unit) {
    Column {
        Text(text = "API SETTINGS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(12.dp))
        
        Surface(
            color = CardBackground,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VpnKey, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Backup API Key", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (profile.backupApiKey.isBlank()) "None provided" else "••••••••••••${profile.backupApiKey.takeLast(4)}",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Used automatically if the main key hits a limit or fails.",
                    color = TextSecondary.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun NotificationSettingsSection(profile: UserProfile, onUpdateProfile: (UserProfile) -> Unit) {
    Column {
        Text(text = "NOTIFICATION SETTINGS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(12.dp))
        
        Surface(
            color = CardBackground,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Motivation Mode", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "How aggressive should the AI be?", color = TextSecondary, fontSize = 12.sp)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModeChip("Gentle", profile.notificationMode == "gentle", Modifier.weight(1f)) {
                        onUpdateProfile(profile.copy(notificationMode = "gentle"))
                    }
                    ModeChip("Balanced", profile.notificationMode == "balanced", Modifier.weight(1f)) {
                        onUpdateProfile(profile.copy(notificationMode = "balanced"))
                    }
                    ModeChip("Aggressive", profile.notificationMode == "aggressive", Modifier.weight(1f)) {
                        onUpdateProfile(profile.copy(notificationMode = "aggressive"))
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                val description = when(profile.notificationMode) {
                    "gentle" -> "AI will send kind and soft reminders. 🥺"
                    "balanced" -> "A mix of professional and light-hearted nudges. ✨"
                    "aggressive" -> "AI will roast you if you miss your goals. 🔥👹"
                    else -> ""
                }
                Text(text = description, color = AccentPurple, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun ModeChip(label: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (isSelected) PrimaryPurple else InputBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label, 
                color = if (isSelected) Color.White else TextSecondary, 
                fontSize = 12.sp, 
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProfileHeaderCard(profile: UserProfile, onEditClick: () -> Unit) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(PrimaryPurple, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (profile.name.isNotEmpty()) profile.name.take(1).uppercase() else "U",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(text = profile.name, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = profile.goal.ifBlank { "Fitness Journey" }, color = PrimaryPurple, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "🔥")
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Surface(
                color = InputBackground,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .width(120.dp)
                    .height(36.dp)
                    .clickable { onEditClick() }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Rounded.Edit, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Edit Profile", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var editedProfile by remember { mutableStateOf(profile) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        title = { Text("Edit Profile", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                NutriAITextField(
                    value = editedProfile.name,
                    onValueChange = { editedProfile = editedProfile.copy(name = it) },
                    label = "Name",
                    leadingIcon = Icons.Rounded.Person
                )
                NutriAITextField(
                    value = editedProfile.age.toString(),
                    onValueChange = { editedProfile = editedProfile.copy(age = it.toIntOrNull() ?: 0) },
                    label = "Age",
                    leadingIcon = Icons.Rounded.Cake,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                NutriAITextField(
                    value = editedProfile.weight.toString(),
                    onValueChange = { editedProfile = editedProfile.copy(weight = it.toFloatOrNull() ?: 0f) },
                    label = "Weight (kg)",
                    leadingIcon = Icons.Rounded.Scale,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                NutriAITextField(
                    value = editedProfile.height.toString(),
                    onValueChange = { editedProfile = editedProfile.copy(height = it.toFloatOrNull() ?: 0f) },
                    label = "Height (cm)",
                    leadingIcon = Icons.Rounded.Height,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                NutriAITextField(
                    value = editedProfile.backupApiKey,
                    onValueChange = { editedProfile = editedProfile.copy(backupApiKey = it) },
                    label = "Backup API Key (Optional)",
                    leadingIcon = Icons.Rounded.VpnKey
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(editedProfile) }) {
                Text("Save", color = PrimaryPurple)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun BodyMetricsSection(profile: UserProfile) {
    Column {
        Text(text = "BODY METRICS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(12.dp))
        
        MetricItem(Icons.Rounded.Cake, "Age", "${profile.age} years")
        MetricItem(Icons.Rounded.Scale, "Weight", "${profile.weight} kg")
        MetricItem(Icons.Rounded.Height, "Height", "${profile.height} cm")
        MetricItem(Icons.Rounded.AdsClick, "Target Weight", "${profile.targetWeight} kg")
    }
}

@Composable
fun FitnessProfileSection(profile: UserProfile) {
    Column {
        Text(text = "FITNESS PROFILE", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(12.dp))
        
        MetricItem(Icons.Rounded.LocalFireDepartment, "Goal", profile.goal)
        MetricItem(Icons.Rounded.LocalFireDepartment, "Daily Calorie Goal", "${profile.dailyCalorieGoal} kcal")
    }
}

@Composable
fun MetricItem(icon: ImageVector, label: String, value: String) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(InputBackground, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text(text = value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    NutriAITheme {
        ProfileScreen(userProfile = UserProfile(), onUpdateProfile = {})
    }
}
