package com.example.weatherforecast

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofi++++++++++++++++++++++++++++++++++++++++++++t2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var locationHelper: LocationHelper
    private lateinit var weatherDao: WeatherDao
    private lateinit var tvCity: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvDescription: TextView
    private lateinit var rvForecast: RecyclerView
    private lateinit var forecastAdapter: ForecastAdapter
    private val apiKey = "151c94094edb6f909f6e4c27309aa53d" // Replace with your API key or use BuildConfig

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
            ) {
                fetchWeather()
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize UI
        tvCity = findViewById(R.id.tvCity)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvDescription = findViewById(R.id.tvDescription)
        rvForecast = findViewById(R.id.rvForecast)
        forecastAdapter = ForecastAdapter()
        rvForecast.layoutManager = LinearLayoutManager(this)
        rvForecast.adapter = forecastAdapter

        // Initialize helpers
        locationHelper = LocationHelper(this)
        weatherDao = AppDatabase.getDatabase(this).weatherDao()

        // Request notification permission for Android 13+
        requestNotificationPermission()

        // Check permissions and fetch weather
        checkLocationPermissions()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(permission), 100)
            }
        }
    }

    private fun checkLocationPermissions() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            locationPermissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            fetchWeather()
        }
    }

    private fun fetchWeather() {
        CoroutineScope(Dispatchers.Main).launch {
            val location = locationHelper.getLastLocation()
            if (location != null) {
                val (lat, lon) = location
                fetchCurrentWeather(lat, lon)
                fetchForecast(lat, lon)
            } else {
                // Load cached data
                val cachedWeather = weatherDao.getWeather("current")
                if (cachedWeather != null) {
                    tvCity.text = cachedWeather.city
                    tvTemperature.text = "${cachedWeather.temperature}°C"
                    tvDescription.text = cachedWeather.description
                } else {
                    Toast.makeText(this@MainActivity, "Unable to get location", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun fetchCurrentWeather(lat: Double, lon: Double) {
        ApiClient.weatherApiService.getCurrentWeather(lat, lon, "metric", apiKey)
            .enqueue(object : Callback<WeatherResponse> {
                override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let { weather ->
                            tvCity.text = weather.name
                            tvTemperature.text = "${weather.main.temp}°C"
                            tvDescription.text = weather.weather[0].description
                            // Cache data
                            CoroutineScope(Dispatchers.IO).launch {
                                weatherDao.insert(
                                    WeatherEntity(
                                        city = weather.name,
                                        temperature = weather.main.temp,
                                        description = weather.weather[0].description,
                                        timestamp = System.currentTimeMillis()
                                    )
                                )
                            }
                            // Simulate alert if temp is low
                            if (weather.main.temp < 10) {
                                sendWeatherAlert("Cold Weather Alert", "Temperature is ${weather.main.temp}°C in ${weather.name}")
                            }
                        }
                    } else {
                        Toast.makeText(this@MainActivity, "Error fetching weather", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                    Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun fetchForecast(lat: Double, lon: Double) {
        ApiClient.weatherApiService.getForecast(lat, lon, "metric", apiKey)
            .enqueue(object : Callback<ForecastResponse> {
                override fun onResponse(call: Call<ForecastResponse>, response: Response<ForecastResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let { forecast ->
                            forecastAdapter.submitList(forecast.list)
                        }
                    }
                }

                override fun onFailure(call: Call<ForecastResponse>, t: Throwable) {
                    Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun sendWeatherAlert(title: String, message: String) {
        val channelId = "weather_alerts"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Weather Alerts",
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(2, notification)
    }
}