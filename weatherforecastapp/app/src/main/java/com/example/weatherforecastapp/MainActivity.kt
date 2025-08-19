package com.example.weatherforecastapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.example.weatherforecastapp.data.model.WeatherData
import com.example.weatherforecastapp.data.remote.ForecastResponse
import com.example.weatherforecastapp.databinding.ActivityMainBinding
import com.example.weatherforecastapp.ui.ForecastAdapter
import com.example.weatherforecastapp.ui.WeatherViewModel
import com.example.weatherforecastapp.util.LocationService
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

private const val TAG = "MainActivity"

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: WeatherViewModel
    private lateinit var locationService: LocationService
    private lateinit var forecastAdapter: ForecastAdapter

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) ||
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                startLocationUpdates()
            }
            else -> {
                Toast.makeText(this, "Location permission is required", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Manually fetch and log the FCM token
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    Log.d("FCM_TOKEN", "Manual fetch FCM token: $token")
                } else {
                    Log.e("FCM_TOKEN", "Fetching FCM token failed", task.exception)
                }
            }

            setupViewModel()
            setupRecyclerView()
            setupSwipeRefresh()
            checkLocationPermission()
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate", e)
            Toast.makeText(this, "Error initializing app: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupViewModel() {
        try {
            viewModel = ViewModelProvider(this)[WeatherViewModel::class.java]
            locationService = LocationService(this)

            lifecycleScope.launch {
                try {
                    viewModel.currentWeather.collect { weather ->
                        updateWeatherUI(weather)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error collecting current weather", e)
                }
            }

            lifecycleScope.launch {
                try {
                    viewModel.forecast.collect { forecast ->
                        forecast?.let {
                            forecastAdapter.submitList(it.list)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error collecting forecast", e)
                }
            }

            lifecycleScope.launch {
                try {
                    viewModel.error.collect { error ->
                        error?.let {
                            Toast.makeText(this@MainActivity, it, Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error collecting error updates", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in setupViewModel", e)
            Toast.makeText(this, "Error setting up ViewModel: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView() {
        try {
            forecastAdapter = ForecastAdapter()
            binding.forecastRecyclerView.apply {
                layoutManager = LinearLayoutManager(this@MainActivity)
                adapter = forecastAdapter
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in setupRecyclerView", e)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            checkLocationPermission()
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                startLocationUpdates()
            }
            else -> {
                locationPermissionRequest.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ))
            }
        }
    }

    private fun startLocationUpdates() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                locationService.getLocationUpdates().collect { location ->
                    viewModel.updateWeather(location.latitude, location.longitude)
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in location updates", e)
                binding.progressBar.visibility = View.GONE
                binding.swipeRefreshLayout.isRefreshing = false
                Toast.makeText(this@MainActivity, "Error getting location: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateWeatherUI(weather: WeatherData?) {
        try {
            weather?.let {
                binding.cityName.text = it.cityName
                binding.temperature.text = "${it.temperature}°C"
                binding.weatherDescription.text = it.description
                binding.humidity.text = "${it.humidity}%"
                binding.windSpeed.text = "${it.windSpeed} m/s"
                binding.pressure.text = "${it.pressure} hPa"

                val iconUrl = "https://openweathermap.org/img/wn/${it.icon}@2x.png"
                Glide.with(this)
                    .load(iconUrl)
                    .into(binding.weatherIcon)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating UI", e)
        }
    }
}