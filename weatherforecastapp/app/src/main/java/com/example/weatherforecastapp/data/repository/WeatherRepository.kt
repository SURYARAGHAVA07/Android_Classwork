package com.example.weatherforecastapp.data.repository

import com.example.weatherforecastapp.data.local.WeatherDao
import com.example.weatherforecastapp.data.model.WeatherData
import com.example.weatherforecastapp.data.remote.WeatherApiService
import kotlinx.coroutines.flow.Flow
import java.util.Date
import java.util.concurrent.TimeUnit

class WeatherRepository(
    private val weatherDao: WeatherDao,
    private val weatherApiService: WeatherApiService,
    private val apiKey: String
) {
    fun getLatestWeather(): Flow<WeatherData?> {
        return weatherDao.getLatestWeather()
    }

    fun getRecentWeather(): Flow<List<WeatherData>> {
        val twentyFourHoursAgo = Date(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24))
        return weatherDao.getRecentWeather(twentyFourHoursAgo)
    }

    suspend fun fetchAndSaveCurrentWeather(latitude: Double, longitude: Double) {
        try {
            val response = weatherApiService.getCurrentWeather(latitude, longitude, apiKey)
            val weatherData = WeatherData(
                temperature = response.main.temp,
                feelsLike = response.main.feels_like,
                humidity = response.main.humidity,
                pressure = response.main.pressure,
                windSpeed = response.wind.speed,
                description = response.weather.firstOrNull()?.description ?: "",
                icon = response.weather.firstOrNull()?.icon ?: "",
                timestamp = Date(),
                latitude = latitude,
                longitude = longitude,
                cityName = response.name
            )
            weatherDao.insertWeatherData(weatherData)
            
            // Clean up old data
            val oldDataThreshold = Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7))
            weatherDao.deleteOldData(oldDataThreshold)
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun getForecast(latitude: Double, longitude: Double) =
        weatherApiService.getForecast(latitude, longitude, apiKey)
} 