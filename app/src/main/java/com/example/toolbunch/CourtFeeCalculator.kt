package com.example.toolbunch

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil


@Composable
fun CourtFeeCalculator(navController: NavHostController,sharedViewModel: CalculatorViewModel) {
    val numericValue = sharedViewModel.marketValue
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    var formattedValue by remember {
        mutableStateOf(kotlin.math.ceil(numericValue).toInt().toString())
    }
    var courtFee by remember { mutableStateOf("0.00") }

    AppScreenLayout(
        title = "Court Fee Calculator",
        accentColor = Color(0xFFDA7A32)
    ) {
        // Use Box to center the content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp), // Optional padding around the content
            contentAlignment = Alignment.Center // Center the content
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally // Center items horizontally
            ) {
                OutlinedTextField(
                    value = formattedValue,
                    modifier = Modifier
                        .fillMaxWidth(fraction = 0.9f),
                    textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                    onValueChange = { newValue ->
                        formattedValue = newValue
                            .replace(Regex("[^0-9.]"), "")
                            .split(".")
                            .firstOrNull()
                            ?: ""
                    },
                    label = { Text("Enter Suit Value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val numericValue = kotlin.math.ceil(
                            formattedValue
                                .replace(",", "")
                                .toDoubleOrNull()
                                ?: 0.0
                        )

                        courtFee = String.format(
                            Locale("en", "IN"),
                            "%.2f",
                            calculateCourtFee(numericValue)
                        )
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Submit")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Court Fee: $courtFee",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp), // Add padding around the text
                    style = TextStyle(
                        color = Color.Blue, // Change color to blue
                        fontSize = 20.sp, // Increase font size
                        fontWeight = FontWeight.Bold // Make the text bold
                    )
                )
            }
        }
    }
}

private fun calculateCourtFee(x: Double): Double = AppCalculations.calculateCourtFee(x)

