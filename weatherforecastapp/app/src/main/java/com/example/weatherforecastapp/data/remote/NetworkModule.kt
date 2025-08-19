package com.example.weatherforecastapp.data.remote

import android.util.Log
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object NetworkModule {
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
    private const val TAG = "NetworkModule"

    private val customDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            return try {
                // Try system DNS first
                Dns.SYSTEM.lookup(hostname)
            } catch (e: UnknownHostException) {
                Log.e(TAG, "System DNS lookup failed for $hostname", e)
                try {
                    // If system DNS fails, try using Google's DNS directly
                    val googleDnsServer = InetAddress.getByName("8.8.8.8")
                    val addresses = InetAddress.getAllByName(hostname)
                    addresses.toList()
                } catch (e: UnknownHostException) {
                    Log.e(TAG, "Google DNS lookup failed for $hostname", e)
                    throw e
                }
            }
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .dns(customDns)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val weatherApiService: WeatherApiService = retrofit.create(WeatherApiService::class.java)
} 