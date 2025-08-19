package com.example.weatherforecast

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WeatherDao {
    @Insert
    suspend fun insert(weather: WeatherEntity)

    @Query("SELECT * FROM weather WHERE id = :id")
    suspend fun getWeather(id: String): WeatherEntity?
}