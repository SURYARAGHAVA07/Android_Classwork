package com.example.weatherforecast

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ForecastAdapter : RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder>() {
    private var forecastList: List<ForecastItem> = emptyList()

    class ForecastViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvForecastTemp: TextView = itemView.findViewById(R.id.tvForecastTemp)
        val tvForecastDesc: TextView = itemView.findViewById(R.id.tvForecastDesc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_forecast, parent, false)
        return ForecastViewHolder(view)
    }

    override fun onBindViewHolder(holder: ForecastViewHolder, position: Int) {
        val forecast = forecastList[position]
        val date = Date(forecast.dt * 1000)
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        holder.tvDate.text = sdf.format(date)
        holder.tvForecastTemp.text = "${forecast.main.temp}°C"
        holder.tvForecastDesc.text = forecast.weather[0].description
    }

    override fun getItemCount(): Int = forecastList.size

    fun submitList(newList: List<ForecastItem>) {
        forecastList = newList
        notifyDataSetChanged()
    }
}