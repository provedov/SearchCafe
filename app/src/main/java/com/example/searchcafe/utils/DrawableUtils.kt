package com.example.searchcafe.utils

import android.content.Context

fun getDrawableId(
    context: Context,
    imageName: String
): Int {

    return context.resources.getIdentifier(
        imageName,
        "drawable",
        context.packageName
    )
}