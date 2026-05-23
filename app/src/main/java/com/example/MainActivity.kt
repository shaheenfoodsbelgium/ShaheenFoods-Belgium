package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        Crossfade(targetState = viewModel.currentScreen, label = "ScreenTransition") { screen ->
                            when (screen) {
                                MainViewModel.Screen.Register -> RegisterScreen(viewModel)
                                MainViewModel.Screen.Login -> LoginScreen(viewModel)
                                MainViewModel.Screen.Catalog -> CatalogScreen(viewModel)
                                MainViewModel.Screen.ProductDetail -> ProductDetailScreen(viewModel)
                                MainViewModel.Screen.Cart -> CartScreen(viewModel)
                                MainViewModel.Screen.PastOrders -> PastOrdersScreen(viewModel)
                                MainViewModel.Screen.AdminDashboard -> AdminDashboardScreen(viewModel)
                                MainViewModel.Screen.InvoiceNoteViewer -> InvoiceNoteViewer(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
