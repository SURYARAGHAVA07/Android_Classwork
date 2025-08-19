package com.example.weatherforecast

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather")
data class WeatherEntity(
    @PrimaryKey val id: String = "current",
    val city: String,
    val temperature: Float,
    val description: String,
    val timestamp: Long
)