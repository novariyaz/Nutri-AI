package com.build.nutriai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.build.nutriai.data.local.entity.UserProfile
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
import com.build.nutriai.ui.scan.SearchFoodScreen
import com.build.nutriai.ui.onboarding.OnboardingScreen
import com.build.nutriai.ui.splash.SplashScreen
import com.build.nutriai.ui.insights.InsightsScreen
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

@Composable
fun NavGraph(
    navController: NavHostController,
    mainViewModel: MainViewModel
) {
    val userProfile by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val dailyLog by mainViewModel.todayLog.collectAsStateWithLifecycle()
    val chatMessages = mainViewModel.chatMessages
    val isChatLoading by mainViewModel.isChatLoading.collectAsStateWithLifecycle()
    val isLoggedIn by mainViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val dailyTasks by mainViewModel.dailyTasks.collectAsStateWithLifecycle()
    val completedTask by mainViewModel.completedTask.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(isLoggedIn, userProfile) {
        if (isLoggedIn == true && userProfile != null) {
            val startRoute = if (userProfile?.age == 0) Screen.Onboarding.route else Screen.Home.route
            val currentRoute = navController.currentDestination?.route
            if (currentRoute == Screen.Splash.route || currentRoute == Screen.Login.route) {
                navController.navigate(startRoute) {
                    popUpTo(currentRoute!!) { inclusive = true }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        mainViewModel.checkLoginStatus()
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            fadeIn(animationSpec = tween(500)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(500)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(500)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(500)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(500)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(500)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(500)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(500)
            )
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNext = {
                    val target = if (isLoggedIn == true) {
                        if (userProfile?.age == 0) Screen.Onboarding.route else Screen.Home.route
                    } else {
                        if (isLoggedIn == false) Screen.Login.route else Screen.Splash.route
                    }
                    if (target != Screen.Splash.route) {
                        navController.navigate(target) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(onLoginSuccess = { mainViewModel.login() })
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
            HomeScreen(
                mainViewModel = mainViewModel,
                userProfile = userProfile ?: com.build.nutriai.data.local.entity.UserProfile(),
                dailyLog = dailyLog,
                dailyTasks = dailyTasks,
                onAddWater = { mainViewModel.addWater(it) },
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                completedTask = completedTask,
                onPopupDismissed = { mainViewModel.clearCompletedTask() }
            )
        }
        val backToHome = {
            navController.navigate(Screen.Home.route) {
                popUpTo(navController.graph.startDestinationId) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
        composable(Screen.Diet.route) {
            val dietPlanResource by mainViewModel.dietPlan.collectAsStateWithLifecycle()
            DietScreen(
                planResource = dietPlanResource,
                onGenerate = { duration, foodType, budget -> 
                    mainViewModel.generateDietPlan(duration, foodType, budget) 
                },
                onBackToHome = { backToHome() }
            )
        }
        composable(Screen.Workout.route) {
            val workoutPlanResource by mainViewModel.workoutPlan.collectAsStateWithLifecycle()
            WorkoutScreen(
                planResource = workoutPlanResource,
                onGenerate = { mainViewModel.generateWorkoutPlan() },
                onBackToHome = { backToHome() }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                mainViewModel = mainViewModel,
                userProfile = userProfile ?: com.build.nutriai.data.local.entity.UserProfile(),
                onUpdateProfile = { mainViewModel.updateProfile(it) },
                onBackToHome = { backToHome() }
            )
        }
        composable(Screen.Chat.route) {
            ChatScreen(
                messages = chatMessages,
                isLoading = isChatLoading,
                onSendMessage = { mainViewModel.sendMessage(it) },
                onBackToHome = { backToHome() }
            )
        }
        composable(Screen.Scan.route) {
            ScanScreen(
                onScan = { base64, isBarcode, callback -> 
                    mainViewModel.scanImage(base64, isBarcode) { res -> callback(res) }
                },
                onBarcodeScan = { barcode, callback ->
                    mainViewModel.getProductByBarcode(barcode) { res -> callback(res) }
                },
                onLogMeal = { cal, pro, carb, fat ->
                    mainViewModel.logMeal(cal, pro, carb, fat) {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                },
                onNavigateToSearch = { navController.navigate(Screen.SearchFood.route) },
                onBackToHome = { backToHome() }
            )
        }
        composable(Screen.SearchFood.route) {
            SearchFoodScreen(
                onLogMeal = { cal, pro, carb, fat ->
                    mainViewModel.logMeal(cal, pro, carb, fat) {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                },
                onBack = { navController.popBackStack() },
                onBackToHome = { backToHome() }
            )
        }
    }
}
