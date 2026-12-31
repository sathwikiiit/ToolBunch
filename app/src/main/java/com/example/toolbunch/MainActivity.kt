package com.example.toolbunch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.toolbunch.ui.theme.ToolBunchTheme

class CalculatorViewModel : ViewModel() {
    private var _marketValue = mutableDoubleStateOf(0.0) // Backing field
    var marketValue: Double
        get() = _marketValue.doubleValue
        set(value) {
            _marketValue.doubleValue = value // Custom setter
        }
}

class MainActivity : ComponentActivity() {
    private val sharedViewModel: CalculatorViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToolBunchTheme {
                NavigationGraph(sharedViewModel)
            }
        }
    }
    @Composable
    fun NavigationGraph(sharedViewModel:CalculatorViewModel) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "grid") {
            composable("grid") { GridScreen(navController) }
            composable("szCalc") { LandSizeCalculator(navController, sharedViewModel) }
            composable("cFee") { CourtFeeCalculator(navController, sharedViewModel) }
            composable("calc") { Calculator(navController, sharedViewModel) }
            composable("legalSearch"){
                LegalSearch()
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        ToolBunchTheme {
            var db = DbHelper(context = this)
        }
    }
}