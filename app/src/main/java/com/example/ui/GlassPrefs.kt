package com.example.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Persisted "Surface style" choice: "glass" (liquid glass), "frosted" or "solid". */
object GlassPrefs {
    private const val FILE = "surfora_ui"
    private const val KEY = "surface_style"

    var surfaceStyle by mutableStateOf("glass")
        private set

    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val saved = context.applicationContext
            .getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY, "glass")
        surfaceStyle = saved ?: "glass"
    }

    fun setStyle(context: Context, value: String) {
        surfaceStyle = value
        context.applicationContext
            .getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, value)
            .apply()
    }
}
