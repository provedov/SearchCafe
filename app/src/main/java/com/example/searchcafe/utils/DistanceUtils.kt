package com.example.searchcafe.utils

import com.yandex.mapkit.geometry.Point
import kotlin.math.*

fun distance(
    p1: Point,
    p2: Point
): Double {

    val R = 6371000.0

    val dLat = Math.toRadians(
        p2.latitude - p1.latitude
    )

    val dLon = Math.toRadians(
        p2.longitude - p1.longitude
    )

    val a =
        sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(p1.latitude)) *
                cos(Math.toRadians(p2.latitude)) *
                sin(dLon / 2) *
                sin(dLon / 2)

    val c = 2 * atan2(
        sqrt(a),
        sqrt(1 - a)
    )

    return R * c
}