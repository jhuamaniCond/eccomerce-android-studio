package com.example.labtiecomerce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.labtiecomerce.navigation.AppNavGraph
import com.example.labtiecomerce.ui.theme.LabTiEcomerceTheme
import com.example.labtiecomerce.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LabTiEcomerceTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ShopNowApp()
                }
            }
        }
    }
}

@Composable
fun ShopNowApp() {
    val navController = rememberNavController()
    val viewModel: AppViewModel = viewModel()
    AppNavGraph(navController = navController, viewModel = viewModel)
}