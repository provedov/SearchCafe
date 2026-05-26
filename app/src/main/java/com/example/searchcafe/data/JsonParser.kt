package com.example.searchcafe.data

import android.content.Context
import com.example.searchcafe.model.MenuItem
import com.example.searchcafe.model.Place
import org.json.JSONArray

fun loadJson(context: Context): String =
    context.assets.open("places.json")
        .bufferedReader()
        .use { it.readText() }

fun parsePlaces(json: String): List<Place> {

    val list = mutableListOf<Place>()

    val array = JSONArray(json)

    for (i in 0 until array.length()) {

        val obj = array.getJSONObject(i)

        val menuArray = obj.getJSONArray("menu")

        val menuList = mutableListOf<MenuItem>()

        for (j in 0 until menuArray.length()) {

            val m = menuArray.getJSONObject(j)

            menuList.add(
                MenuItem(
                    m.getString("item"),
                    m.getInt("price"),
                    m.getString("image")
                )
            )
        }

        list.add(
            Place(
                obj.getString("name"),
                obj.getString("address"),
                obj.getDouble("latitude"),
                obj.getDouble("longitude"),
                obj.getString("work_hours"),
                obj.getString("booking_time"),
                obj.getInt("free_places"),
                menuList
            )
        )
    }

    return list
}