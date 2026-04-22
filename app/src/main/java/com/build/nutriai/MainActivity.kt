package com.build.nutriai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.build.nutriai.data.local.NutriDatabase
import com.build.nutriai.data.remote.GeminiApiService
import com.build.nutriai.data.repository.NutriRepository
import com.build.nutriai.navigation.NavGraph
import com.build.nutriai.ui.components.BottomNavBar
import com.build.nutriai.ui.theme.NutriAITheme
import com.build.nutriai.viewmodel.MainViewModel
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = Room.databaseBuilder(
            applicationContext,
            NutriDatabase::class.java, "nutri-db"
        ).build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        
        val geminiApi = retrofit.create(GeminiApiService::class.java)
        val repository = NutriRepository(db.userDao(), geminiApi)

        setContent {
            NutriAITheme {
                val navController = rememberNavController()
                val mainViewModel: MainViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            return MainViewModel(repository) as T
                        }
                    }
                )

                androidx.compose.runtime.LaunchedEffect(Unit) {
                    mainViewModel.checkAndResetDailyLog()
                }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = { BottomNavBar(navController) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)) {
                        NavGraph(navController = navController, mainViewModel = mainViewModel)
                    }
                }
            }
        }
    }
}
