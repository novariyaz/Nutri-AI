package com.build.nutriai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.build.nutriai.navigation.Screen
import com.build.nutriai.ui.theme.*

@Composable
fun BottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
        NavigationItem.Home,
        NavigationItem.Diet,
        NavigationItem.Scan,
        NavigationItem.Workout,
        NavigationItem.Chat
    )

    if (currentRoute == Screen.Login.route) return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                if (item == NavigationItem.Scan) {
                    ScanButton(onClick = { navController.navigate(item.screen.route) })
                } else {
                    NavItem(
                        item = item,
                        isSelected = currentRoute == item.screen.route,
                        onClick = {
                            if (currentRoute != item.screen.route) {
                                navController.navigate(item.screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NavItem(item: NavigationItem, isSelected: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
            contentDescription = null,
            tint = if (isSelected) PrimaryPurple else TextSecondary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun ScanButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(
                brush = Brush.linearGradient(listOf(GradientStart, GradientEnd)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Rounded.QrCodeScanner,
                contentDescription = "Scan Food",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

sealed class NavigationItem(
    val screen: Screen,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : NavigationItem(Screen.Home, Icons.Rounded.Home, Icons.Rounded.Home)
    object Diet : NavigationItem(Screen.Diet, Icons.Rounded.Restaurant, Icons.Rounded.Restaurant)
    object Scan : NavigationItem(Screen.Scan, Icons.Rounded.QrCodeScanner, Icons.Rounded.QrCodeScanner)
    object Workout : NavigationItem(Screen.Workout, Icons.Rounded.FitnessCenter, Icons.Rounded.FitnessCenter)
    object Chat : NavigationItem(Screen.Chat, Icons.Rounded.ChatBubble, Icons.Rounded.ChatBubble)
}
