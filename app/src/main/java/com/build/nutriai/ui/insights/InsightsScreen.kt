package com.build.nutriai.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.ui.theme.*
import com.build.nutriai.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    insightsResource: Resource<String>?,
    onGenerate: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "AI Insights",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onGenerate) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Refresh", tint = PrimaryPurple)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (insightsResource) {
                is Resource.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = PrimaryPurple)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Analyzing your progress...", color = TextSecondary)
                    }
                }
                is Resource.Success -> {
                    val content = insightsResource.data ?: ""
                    
                    val nutrientAnalysis = if (content.contains("# Nutrient Analysis")) {
                        content.substringAfter("# Nutrient Analysis").substringBefore("# Smart Grocery List").trim()
                    } else if (content.contains("Nutrient Analysis")) {
                         content.substringAfter("Nutrient Analysis").substringBefore("Smart Grocery List").trim()
                    } else {
                        content.take(content.length / 2)
                    }

                    val groceryList = if (content.contains("# Smart Grocery List")) {
                        content.substringAfter("# Smart Grocery List").trim()
                    } else if (content.contains("Smart Grocery List")) {
                        content.substringAfter("Smart Grocery List").trim()
                    } else {
                        content.takeLast(content.length / 2)
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(24.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        item {
                            InsightSection(
                                title = "Nutrient Analysis",
                                icon = Icons.Rounded.AutoAwesome,
                                content = nutrientAnalysis,
                                color = PrimaryPurple
                            )
                        }
                        item {
                            InsightSection(
                                title = "Smart Grocery List",
                                icon = Icons.Rounded.ShoppingCart,
                                content = groceryList,
                                color = SuccessGreen
                            )
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
                is Resource.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = insightsResource.message ?: "Error", color = Color.Red)
                        Button(onClick = onGenerate, modifier = Modifier.padding(top = 16.dp)) {
                            Text("Retry")
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Rounded.Lightbulb, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Discover patterns in your diet and get a personalized grocery list.",
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onGenerate,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                        ) {
                            Text("Generate Insights")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InsightSection(title: String, icon: ImageVector, content: String, color: Color) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(color.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = title, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = content.replace("- ", "• ").replace("*", "").trim(),
                color = TextSecondary,
                fontSize = 15.sp,
                lineHeight = 24.sp,
                style = androidx.compose.ui.text.TextStyle(letterSpacing = 0.5.sp)
            )
        }
    }
}
