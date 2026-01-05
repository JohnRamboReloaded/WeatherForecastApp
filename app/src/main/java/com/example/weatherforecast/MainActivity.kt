package com.example.weatherforecast

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.weatherforecast.databinding.ActivityMainBinding
import org.json.JSONException
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    // API CONFIGURATION - REPLACE WITH YOUR OWN API KEY
    // Get your free API key from: https://openweathermap.org/api
    private val API_KEY = "a01e1fa9c049a835f9f33414779a032c" // ← REPLACE THIS!
    private val BASE_URL = "https://api.openweathermap.org/data/2.5/weather"

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
    }

    private fun setupUI() {
        binding.btnGetWeather.setOnClickListener {
            val cityName = binding.etCityName.text.toString().trim()

            if (cityName.isEmpty()) {
                showError("Please enter a city name")
                return@setOnClickListener
            }

            fetchWeatherData(cityName)
        }
    }

    private fun fetchWeatherData(cityName: String) {
        showLoading(true)

        val url = "$BASE_URL?q=$cityName&appid=$API_KEY&units=metric"

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            Response.Listener { response ->
                try {
                    parseWeatherData(response)
                } catch (e: JSONException) {
                    showError("Failed to parse weather data")
                    showLoading(false)
                }
            },
            Response.ErrorListener { error ->
                when {
                    error.networkResponse == null -> {
                        showError("No internet connection. Please check your network.")
                    }
                    error.networkResponse.statusCode == 404 -> {
                        showError("City not found. Please check the city name.")
                    }
                    error.networkResponse.statusCode == 401 -> {
                        showError("Invalid API key. Please check your configuration.")
                    }
                    else -> {
                        showError("Failed to fetch weather data: ${error.message}")
                    }
                }
                showLoading(false)
            }
        )

        // Add request to Volley request queue
        Volley.newRequestQueue(this).add(jsonObjectRequest)
    }

    @SuppressLint("SetTextI18n")
    private fun parseWeatherData(jsonObject: JSONObject) {
        try {
            // Extract weather data from JSON response
            val cityName = jsonObject.getString("name")
            val main = jsonObject.getJSONObject("main")
            val temperature = main.getDouble("temp")
            val weatherArray = jsonObject.getJSONArray("weather")
            val weatherObject = weatherArray.getJSONObject(0)
            val weatherCondition = weatherObject.getString("main")
            val weatherDescription = weatherObject.getString("description")

            // Update UI on main thread
            runOnUiThread {
                binding.tvCityName.text = "City: $cityName"
                binding.tvTemperature.text = "Temperature: ${temperature.toInt()}°C"
                binding.tvWeatherCondition.text = "Condition: $weatherCondition"
                binding.tvWeatherDescription.text = "Description: $weatherDescription"

                // Set weather icon based on condition
                setWeatherIcon(weatherCondition)

                showLoading(false)
                binding.weatherResultGroup.visibility = View.VISIBLE
            }

        } catch (e: JSONException) {
            runOnUiThread {
                showError("Error parsing weather data")
                showLoading(false)
            }
        }
    }

    private fun setWeatherIcon(weatherCondition: String) {
        val icon = when (weatherCondition.lowercase()) {
            "clear" -> "☀️"
            "clouds" -> "☁️"
            "rain" -> "🌧️"
            "drizzle" -> "🌦️"
            "thunderstorm" -> "⛈️"
            "snow" -> "❄️"
            "mist", "fog", "haze" -> "🌫️"
            else -> "🌤️"
        }
        binding.tvWeatherIcon.text = icon
    }

    private fun showLoading(isLoading: Boolean) {
        runOnUiThread {
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnGetWeather.isEnabled = !isLoading
            binding.btnGetWeather.text = if (isLoading) "Fetching..." else "Get Weather"
        }
    }

    private fun showError(message: String) {
        runOnUiThread {
            Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
            binding.weatherResultGroup.visibility = View.GONE
        }
    }
}