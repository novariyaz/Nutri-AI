package com.build.nutriai.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.ui.components.NutriAILogo
import com.build.nutriai.ui.theme.DarkBackground
import com.build.nutriai.ui.theme.PrimaryPurple
import com.build.nutriai.ui.theme.TextPrimary
import com.build.nutriai.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onNext: () -> Unit) {
    val scale = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val yOffset = remember { Animatable(50f) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    LaunchedEffect(Unit) {
        // Logo entrance
        launch {
            scale.animateTo(
                targetValue = 1.2f,
                animationSpec = tween(1000, easing = FastOutSlowInEasing)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        
        // Float and fade up
        launch {
            yOffset.animateTo(
                targetValue = 0f,
                animationSpec = tween(1200, easing = FastOutSlowInEasing)
            )
        }

        // Logo rotation
        launch {
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = tween(1500, easing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1f))
            )
        }

        // Text fade in
        launch {
            delay(600)
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(1200)
            )
        }

        delay(3500) // Slightly longer to appreciate the animation
        onNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        // Background Glow Effect
        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(glowScale)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PrimaryPurple.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = androidx.compose.foundation.shape.CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = yOffset.value.dp)
        ) {
            Box(
                modifier = Modifier
                    .scale(scale.value)
                    .graphicsLayer(rotationZ = rotation.value)
                    .shadow(
                        elevation = (20 * scale.value).dp,
                        shape = RoundedCornerShape(24.dp),
                        spotColor = PrimaryPurple,
                        ambientColor = PrimaryPurple
                    )
            ) {
                NutriAILogo(modifier = Modifier.size(100.dp))
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "NutriAI",
                color = TextPrimary,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 10.sp,
                modifier = Modifier.graphicsLayer(alpha = textAlpha.value)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "INTELLIGENCE IN EVERY BITE",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                modifier = Modifier.graphicsLayer(alpha = textAlpha.value)
            )
        }
        
        // Animated loading indicator at the bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
                .graphicsLayer(alpha = textAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LoadingDots()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Personalizing your experience...",
                color = TextSecondary.copy(alpha = 0.6f),
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun LoadingDots() {
    val transition = rememberInfiniteTransition(label = "dots")
    val dotCount = 3
    val dotSize = 8.dp
    val spacing = 8.dp
    
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(dotCount) { index ->
            val delay = index * 200
            val scale by transition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1.5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = delay, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dotScale"
            )
            
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .scale(scale)
                    .background(
                        color = PrimaryPurple.copy(alpha = 0.7f),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
            )
        }
    }
}
