package com.example.testapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.search.*
import com.yandex.runtime.Error
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Circle
import com.yandex.mapkit.map.CircleMapObject
import com.yandex.mapkit.map.CameraListener
import com.yandex.mapkit.map.CameraUpdateReason

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapKitFactory.setApiKey("6ca7e5f8-8d77-4cc1-b4ed-545984c1c7fb")
        MapKitFactory.initialize(this)
        SearchFactory.initialize(this)

        setContent {
            MapScreen()
        }
    }
}

@Composable
fun MapScreen() {

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var radius by remember { mutableStateOf(500.0) }
    var isSelecting by remember { mutableStateOf(false) }
    var circle by remember { mutableStateOf<CircleMapObject?>(null) }

    val currentCircle by rememberUpdatedState(circle)
    val currentRadius by rememberUpdatedState(radius)

    Box(modifier = Modifier.fillMaxSize()) {

        // 🗺️ Карта
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                MapView(context).also { mv ->
                    mapView = mv

                    val startPoint = Point(56.8587, 35.9176) // Тверь

                    mv.map.move(
                        CameraPosition(startPoint, 14.0f, 0.0f, 0.0f)
                    )

                    // движение карты
                    mv.map.addCameraListener(object : CameraListener {
                        override fun onCameraPositionChanged(
                            map: com.yandex.mapkit.map.Map,
                            cameraPosition: CameraPosition,
                            reason: CameraUpdateReason,
                            finished: Boolean
                        ) {
                            currentCircle?.geometry = Circle(
                                cameraPosition.target,
                                currentRadius.toFloat()
                            )
                        }
                    })
                }
            }
        )

        // обновление радиуса
        LaunchedEffect(radius) {
            val mv = mapView ?: return@LaunchedEffect
            val center = mv.map.cameraPosition.target
            circle?.geometry = Circle(center, radius.toFloat())
        }

        // 📱 UI
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {

            if (!isSelecting) {

                Button(onClick = {
                    val mv = mapView ?: return@Button
                    val center = mv.map.cameraPosition.target

                    mv.map.mapObjects.clear()

                    circle = mv.map.mapObjects.addCircle(
                        Circle(center, radius.toFloat())
                    ).apply {
                        fillColor = 0x2200FF00
                        strokeColor = 0xFF00FF00.toInt()
                    }

                    isSelecting = true
                }) {
                    Text("Найти кафе")
                }

            } else {

                Text(
                    text = "Радиус ${(radius / 1000).toString().take(4)} км",
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Slider(
                    value = radius.toFloat(),
                    onValueChange = { radius = it.toDouble() },
                    valueRange = 100f..3000f
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    // ❌ ОТМЕНИТЬ
                    Button(
                        onClick = {
                            val mv = mapView ?: return@Button
                            mv.map.mapObjects.clear()
                            circle = null
                            isSelecting = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Отменить")
                    }

                    // ✅ ПОДТВЕРДИТЬ
                    Button(onClick = {
                        val mv = mapView ?: return@Button
                        val center = mv.map.cameraPosition.target

                        val searchManager = SearchFactory.getInstance()
                            .createSearchManager(SearchManagerType.COMBINED)

                        val searchOptions = SearchOptions().apply {
                            resultPageSize = 20
                        }

                        mv.map.mapObjects.clear()

                        // заново рисуем круг
                        circle = mv.map.mapObjects.addCircle(
                            Circle(center, radius.toFloat())
                        ).apply {
                            fillColor = 0x2200FF00
                            strokeColor = 0xFF00FF00.toInt()
                        }

                        searchManager.submit(
                            "кафе",
                            Geometry.fromBoundingBox(
                                com.yandex.mapkit.geometry.BoundingBox(
                                    Point(center.latitude - 0.02, center.longitude - 0.02),
                                    Point(center.latitude + 0.02, center.longitude + 0.02)
                                )
                            ),
                            searchOptions,
                            object : Session.SearchListener {

                                override fun onSearchResponse(response: Response) {
                                    val results = response.collection.children

                                    println("Найдено объектов: ${results.size}")

                                    for (item in results) {

                                        val point = item.obj?.geometry?.firstOrNull()?.point

                                        if (point != null) {
                                            val dist = distance(center, point)

                                            if (dist <= radius) {
                                                mv.map.mapObjects.addPlacemark(point).apply {
                                                    opacity = 1f
                                                }
                                            }
                                        }
                                    }
                                }

                                override fun onSearchError(error: Error) {
                                    println("Ошибка поиска: $error")
                                }
                            }
                        )

                        isSelecting = false
                    }) {
                        Text("Подтвердить")
                    }
                }
            }
        }
    }

    LaunchedEffect(mapView) {
        mapView?.onStart()
        MapKitFactory.getInstance().onStart()
    }
}

// 📏 расстояние
fun distance(p1: Point, p2: Point): Double {
    val R = 6371000.0

    val dLat = Math.toRadians(p2.latitude - p1.latitude)
    val dLon = Math.toRadians(p2.longitude - p1.longitude)

    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(p1.latitude)) *
            Math.cos(Math.toRadians(p2.latitude)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)

    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return R * c
}