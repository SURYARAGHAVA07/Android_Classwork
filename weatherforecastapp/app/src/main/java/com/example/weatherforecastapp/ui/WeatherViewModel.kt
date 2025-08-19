package com.example.weatherforecastapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherforecastapp.BuildConfig
import com.example.weatherforecastapp.data.local.WeatherDatabase
import com.example.weatherforecastapp.data.model.WeatherData
import com.example.weatherforecastapp.data.remote.ForecastResponse
import com.example.weatherforecastapp.data.remote.NetworkModule
import com.example.weatherforecastapp.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WeatherRepository by lazy {
        WeatherRepository(
            weatherDao = WeatherDatabase.getDatabase(application).weatherDao(),
            weatherApiService = NetworkModule.weatherApiService,
            apiKey = BuildConfig.WEATHER_API_KEY
        )
    }

    private val _currentWeather = MutableStateFlow<WeatherData?>(null)
    val currentWeather: StateFlow<WeatherData?> = _currentWeather

    private val _forecast = MutableStateFlow<ForecastResponse?>(null)
    val forecast: StateFlow<ForecastResponse?> = _forecast

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun updateWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                repository.fetchAndSaveCurrentWeather(latitude, longitude)
                _forecast.value = repository.getForecast(latitude, longitude)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error occurred"
            }
        }
    }

    init {
        viewModelScope.launch {
            try {
                repository.getLatestWeather().collect {
                    _currentWeather.value = it
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error loading saved weather data"
            }
        }
    }
} 