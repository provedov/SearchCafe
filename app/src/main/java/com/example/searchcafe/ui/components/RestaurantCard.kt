package com.example.searchcafe.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.searchcafe.R
import com.example.searchcafe.model.Place
import com.example.searchcafe.utils.getDrawableId
import com.yandex.mapkit.mapview.MapView

@Composable
fun RestaurantCard(
    place: Place,
    mapView: MapView?,
    bookingName: String,
    bookingTime: String,
    bookingSuccess: Boolean,
    onNameChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onBooking: () -> Unit,
    onClose: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),

        shape = RoundedCornerShape(24.dp),

        elevation = CardDefaults.cardElevation(10.dp)
    ) {

        Column(
            modifier = Modifier
                .background(Color(0xFFF5F5F5))
                .padding(16.dp)
                .fillMaxHeight(0.75f)
                .verticalScroll(rememberScrollState())
        ) {

            // НАЗВАНИЕ
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {

                Text(
                    text = place.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // АДРЕС
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {

                Text(
                    text = "📍 ${place.address}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ВРЕМЯ РАБОТЫ
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {

                Text(
                    text = "🕒 ${place.workHours}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // СВОБОДНЫЕ МЕСТА
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {

                Text(
                    text = "🪑 Свободных мест: ${place.freePlaces}",
                    style = MaterialTheme.typography.bodyLarge,
                    color =
                        if (place.freePlaces > 0)
                            Color(0xFF2E7D32)
                        else
                            Color.Red
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ВРЕМЯ БРОНИ
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {

                Text(
                    text = "🍽️ Бронь стола: ${place.bookingTime}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // МЕНЮ
            Text(
                text = "Меню",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(place.menu) { item ->

                    val drawableId = getDrawableId(
                        mapView!!.context,
                        item.imageName
                    ).takeIf { it != 0 } ?: R.drawable.food

                    MenuCard(
                        item = item,
                        drawableId = drawableId
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // БРОНИРОВАНИЕ
            BookingSection(
                place = place,
                bookingName = bookingName,
                bookingTime = bookingTime,
                bookingSuccess = bookingSuccess,
                onNameChange = onNameChange,
                onTimeChange = onTimeChange,
                onBooking = onBooking
            )

            Spacer(modifier = Modifier.height(20.dp))

            // КНОПКА ЗАКРЫТЬ
            Button(
                onClick = onClose,

                modifier = Modifier.align(Alignment.End)
            ) {

                Text("Закрыть")
            }
        }
    }
}