package com.build.nutriai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.build.nutriai.data.local.entity.UserProfile
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.build.nutriai.viewmodel.MainViewModel
import com.build.nutriai.ui.auth.LoginScreen
import com.build.nutriai.ui.home.HomeScreen
import com.build.nutriai.ui.diet.DietScreen
import com.build.nutriai.ui.workout.WorkoutScreen
import com.build.nutriai.ui.profile.ProfileScreen
import com.build.nutriai.ui.chat.ChatScreen
import com.build.nutriai.ui.scan.ScanScreen
import com.build.nutriai.ui.onboarding.OnboardingScreen
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

@Composable
fun NavGraph(
    navController: NavHostController,
    mainViewModel: MainViewModel
) {
    val userProfile by mainViewModel.userProfile.collectAsState()
    val dailyLog by mainViewModel.todayLog.collectAsState()
    val chatMessages = mainViewModel.chatMessages
    val isChatLoading by mainViewModel.isChatLoading.collectAsState()
    val isLoggedIn by mainViewModel.isLoggedIn.collectAsState()
    var scanResult by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLoggedIn, userProfile) {
        if (isLoggedIn == true) {
            val startRoute = if (userProfile?.age == 0) Screen.Onboarding.route else Screen.Home.route
            navController.navigate(startRoute) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        mainViewModel.checkLoginStatus()
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(400)
            ) + fadeIn(animationSpec = tween(400))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(400)
            ) + fadeOut(animationSpec = tween(400))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(400)
            ) + fadeIn(animationSpec = tween(400))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(400)
            ) + fadeOut(animationSpec = tween(400))
        }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    mainViewModel.login()
                }
            )
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    mainViewModel.completeOnboarding(it)
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(userProfile = userProfile ?: UserProfile(), dailyLog = dailyLog)
        }
        composable(Screen.Diet.route) {
            val dietPlan by mainViewModel.dietPlan.collectAsState()
            DietScreen(
                planText = dietPlan,
                onGenerate = { mainViewModel.generateDietPlan() }
            )
        }
        composable(Screen.Workout.route) {
            val workoutPlan by mainViewModel.workoutPlan.collectAsState()
            WorkoutScreen(
                planText = workoutPlan,
                onGenerate = { mainViewModel.generateWorkoutPlan() }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                userProfile = userProfile ?: UserProfile(),
                onUpdateProfile = { mainViewModel.updateProfile(it) }
            )
        }
        composable(Screen.Chat.route) {
            ChatScreen(
                messages = chatMessages,
                isLoading = isChatLoading,
                onSendMessage = { mainViewModel.sendMessage(it) }
            )
        }
        composable(Screen.Scan.route) {
            ScanScreen(
                onScan = { mainViewModel.scanImage(it) { res -> scanResult = res } },
                onLogMeal = { cal, pro, carb, fat ->
                    mainViewModel.logMeal(cal, pro, carb, fat)
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                resultText = scanResult
            )
        }
    }
}
