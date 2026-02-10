package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ElectricityCalculator(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ElectricityCalculator(modifier: Modifier = Modifier) {
    // State variables
    var consumptionInput by remember { mutableStateOf("") }
    var priceSliderValue by remember { mutableStateOf(0f) } // Price in cents
    var isWinterVat by remember { mutableStateOf(false) }

    // Logic
    val consumption = consumptionInput.toDoubleOrNull() ?: 0.0
    
    // Slider float and rounding
    val roundedPriceInCents = ceil(priceSliderValue.toDouble()).toInt()
    val pricePerKwh = roundedPriceInCents / 100.0

    val vatPercentage = if (isWinterVat) 10 else 24
    val costBase = consumption * pricePerKwh
    val vatAmount = (vatPercentage / 100.0) * costBase
    val totalPayment = costBase + vatAmount

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Electricity Cost Calculator",
            style = MaterialTheme.typography.headlineMedium
        )

        // Consumption
        OutlinedTextField(
            value = consumptionInput,
            onValueChange = { consumptionInput = it },
            label = { Text("Consumption (kWh)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // Price information
        Column {
            Text(text = "Price per kWh")
            Text(
                text = "${String.format("%.2f", pricePerKwh)} €/kWh",
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = priceSliderValue,
                onValueChange = { priceSliderValue = it },
                valueRange = 0f..100f // Range 0 to 100 cents
            )
        }

        // VAT button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = isWinterVat,
                onCheckedChange = { isWinterVat = it }
            )
            Text(text = "Lower VAT (10%)")
        }

        // Total
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.medium,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Cost (excl. VAT): ${String.format("%.2f", costBase)} €")
                Text(text = "VAT ($vatPercentage%): ${String.format("%.2f", vatAmount)} €")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "Total Payment: ${String.format("%.2f", totalPayment)} €",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ElectricityCalculatorPreview() {
    MyApplicationTheme {
        ElectricityCalculator()
    }
}
