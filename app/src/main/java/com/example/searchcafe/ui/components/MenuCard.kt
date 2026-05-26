package com.example.searchcafe.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.searchcafe.model.MenuItem

@Composable
fun MenuCard(
    item: MenuItem,
    drawableId: Int
) {

    Card(
        modifier = Modifier
            .width(170.dp)
            .height(240.dp),

        shape = RoundedCornerShape(20.dp),

        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = item.item,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Image(
                painter = painterResource(id = drawableId),
                contentDescription = item.item,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),

                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${item.price}₽",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF2E7D32)
            )
        }
    }
}