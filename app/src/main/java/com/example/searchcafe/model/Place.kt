package com.example.searchcafe.model

data class Place(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val workHours: String,
    val bookingTime: String,
    val freePlaces: Int,
    val menu: List<MenuItem>
)