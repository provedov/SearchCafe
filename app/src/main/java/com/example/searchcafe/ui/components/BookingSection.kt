package com.example.searchcafe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.searchcafe.model.Place

@Composable
fun BookingSection(
    place: Place,
    bookingName: String,
    bookingTime: String,
    bookingSuccess: Boolean,
    onNameChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onBooking: () -> Unit
) {

    val bookingAvailable =
        place.bookingTime != "Недоступно" &&
                place.freePlaces > 0

    if (bookingAvailable) {

        Text(
            text = "Бронирование",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = bookingName,
            onValueChange = onNameChange,

            label = {
                Text("Ваше имя")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = bookingTime,
            onValueChange = onTimeChange,

            label = {
                Text("Время брони")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBooking,

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Забронировать стол")
        }

        if (bookingSuccess) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "✅ Стол успешно забронирован",
                color = Color(0xFF2E7D32)
            )
        }

    } else {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFFFFEBEE),
                    RoundedCornerShape(14.dp)
                )
                .padding(14.dp)
        ) {

            Text(
                text =
                    if (place.bookingTime == "Недоступно")
                        "❌ Онлайн-бронирование недоступно"
                    else
                        "❌ Нет свободных мест",

                color = Color(0xFFC62828)
            )
        }
    }
}