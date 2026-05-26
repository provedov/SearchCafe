package com.example.searchcafe.ui.screens
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import android.graphics.PointF
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.example.searchcafe.data.loadJson
import com.example.searchcafe.data.parsePlaces
import com.example.searchcafe.model.Place
import com.example.searchcafe.ui.components.RadiusSelector
import com.example.searchcafe.ui.components.RestaurantCard
import com.example.searchcafe.utils.distance
import com.yandex.mapkit.geometry.Circle
import com.yandex.mapkit.geometry.Point

import com.yandex.mapkit.map.CameraListener
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.CameraUpdateReason
import com.yandex.mapkit.map.CircleMapObject
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.MapObjectCollection
import com.yandex.mapkit.map.TextStyle

import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider

@Composable
fun MapScreen() {

    var mapView by remember {
        mutableStateOf<MapView?>(null)
    }

    var radius by remember {
        mutableStateOf(500.0)
    }

    var isSelecting by remember {
        mutableStateOf(false)
    }

    var circle by remember {
        mutableStateOf<CircleMapObject?>(null)
    }

    var circleCenter by remember {
        mutableStateOf<Point?>(null)
    }

    var restaurantsCollection by remember {
        mutableStateOf<MapObjectCollection?>(null)
    }

    var selectedPlace by remember {
        mutableStateOf<Place?>(null)
    }

    var bookingName by remember {
        mutableStateOf("")
    }

    var bookingTime by remember {
        mutableStateOf("18:00")
    }

    var bookingSuccess by remember {
        mutableStateOf(false)
    }

    val currentCircle by rememberUpdatedState(circle)
    val currentRadius by rememberUpdatedState(radius)
    val lifecycleOwner = LocalLifecycleOwner.current
    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // КАРТА
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(0f),

            factory = { context ->

                MapView(context).also { mv ->

                    mapView = mv

                    restaurantsCollection =
                        mv.map.mapObjects.addCollection()

                    val startPoint =
                        Point(56.8587, 35.9176)

                    mv.map.move(
                        CameraPosition(
                            startPoint,
                            14f,
                            0f,
                            0f
                        )
                    )

                    mv.map.addCameraListener(
                        object : CameraListener {

                            override fun onCameraPositionChanged(
                                map: com.yandex.mapkit.map.Map,
                                cameraPosition: CameraPosition,
                                reason: CameraUpdateReason,
                                finished: Boolean
                            ) {

                                circleCenter?.let { center ->

                                    currentCircle?.geometry =
                                        Circle(
                                            center,
                                            currentRadius.toFloat()
                                        )
                                }
                            }
                        }
                    )
                }
            }
        )

        // ОБНОВЛЕНИЕ РАДИУСА
        LaunchedEffect(radius) {

            circleCenter?.let { center ->

                circle?.geometry =
                    Circle(
                        center,
                        radius.toFloat()
                    )
            }
        }

        // НИЖНЯЯ ПАНЕЛЬ
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {

            if (!isSelecting) {

                Button(
                    onClick = {

                        val mv =
                            mapView ?: return@Button

                        val center =
                            mv.map.cameraPosition.target

                        circleCenter = center

                        restaurantsCollection?.clear()

                        restaurantsCollection =
                            mv.map.mapObjects.addCollection()

                        circle?.let {
                            mv.map.mapObjects.remove(it)
                        }

                        circle =
                            mv.map.mapObjects.addCircle(
                                Circle(
                                    center,
                                    radius.toFloat()
                                )
                            ).apply {

                                fillColor = 0x2200FF00

                                strokeColor =
                                    0xFF00FF00.toInt()
                            }

                        isSelecting = true
                    }
                ) {

                    Text("Найти кафе")
                }

            } else {

                RadiusSelector(
                    radius = radius,

                    onRadiusChange = {
                        radius = it
                    },

                    onCancel = {

                        restaurantsCollection?.clear()

                        circle = null

                        isSelecting = false
                    },

                    onConfirm = {

                        val mv =
                            mapView ?: return@RadiusSelector

                        val center =
                            mv.map.cameraPosition.target

                        circleCenter = center

                        val json =
                            loadJson(mv.context)

                        val places =
                            parsePlaces(json)

                        restaurantsCollection?.clear()

                        restaurantsCollection =
                            mv.map.mapObjects.addCollection()

                        circle?.let {
                            mv.map.mapObjects.remove(it)
                        }

                        circle =
                            mv.map.mapObjects.addCircle(
                                Circle(
                                    center,
                                    radius.toFloat()
                                )
                            )

                        for (place in places) {

                            val point =
                                Point(
                                    place.latitude,
                                    place.longitude
                                )

                            val dist =
                                distance(center, point)

                            if (dist <= radius) {

                                val placemark =
                                    restaurantsCollection
                                        ?.addPlacemark(point)
                                        ?: continue

                                placemark.userData =
                                    place

                                placemark.setIcon(
                                    ImageProvider.fromResource(
                                        mv.context,
                                        android.R.drawable.ic_dialog_map
                                    ),
                                    IconStyle().apply {

                                        anchor =
                                            PointF(0.5f, 1f)

                                        scale = 0.8f
                                    }
                                )

                                placemark.setText(
                                    place.name,
                                    TextStyle().apply {

                                        size = 12f

                                        placement =
                                            TextStyle.Placement.TOP
                                    }
                                )

                                placemark.addTapListener { mapObject, _ ->

                                    selectedPlace =
                                        mapObject.userData as? Place

                                    true
                                }
                            }
                        }

                        isSelecting = false
                    }
                )
            }
        }

        // КАРТОЧКА РЕСТОРАНА
        selectedPlace?.let { place ->
            DisposableEffect(lifecycleOwner, mapView) {

                val observer = object : DefaultLifecycleObserver {

                    override fun onStart(owner: LifecycleOwner) {

                        mapView?.onStart()
                    }

                    override fun onStop(owner: LifecycleOwner) {

                        mapView?.onStop()
                    }
                }

                lifecycleOwner.lifecycle.addObserver(observer)

                onDispose {

                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
            ) {

                RestaurantCard(
                    place = place,
                    mapView = mapView,

                    bookingName = bookingName,

                    bookingTime = bookingTime,

                    bookingSuccess = bookingSuccess,

                    onNameChange = {
                        bookingName = it
                    },

                    onTimeChange = {
                        bookingTime = it
                    },

                    onBooking = {
                        bookingSuccess = true
                    },

                    onClose = {

                        selectedPlace = null

                        bookingSuccess = false
                    }
                )
            }
        }
    }
}