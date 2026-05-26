package com.example.searchcafe.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RadiusSelector(
    radius: Double,
    onRadiusChange: (Double) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Радиус ${(radius / 1000).toString().take(4)} км"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = radius.toFloat(),
                onValueChange = {
                    onRadiusChange(it.toDouble())
                },
                valueRange = 100f..3000f
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = onCancel
                ) {
                    Text("Отменить")
                }

                Button(
                    onClick = onConfirm
                ) {
                    Text("Подтвердить")
                }
            }
        }
    }
}