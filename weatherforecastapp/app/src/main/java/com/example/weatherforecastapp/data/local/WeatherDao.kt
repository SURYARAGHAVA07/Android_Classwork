package com.example.weatherforecastapp.data.local

import androidx.room.*
import com.example.weatherforecastapp.data.model.WeatherData
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface WeatherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeatherData(weatherData: WeatherData)

    @Query("SELECT * FROM weather_data ORDER BY timestamp DESC LIMIT 1")
    fun getLatestWeather(): Flow<WeatherData?>

    @Query("SELECT * FROM weather_data WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    fun getRecentWeather(startTime: Date): Flow<List<WeatherData>>

    @Query("DELETE FROM weather_data WHERE timestamp < :timestamp")
    suspend fun deleteOldData(timestamp: Date)
} 