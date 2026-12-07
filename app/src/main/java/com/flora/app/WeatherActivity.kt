package com.flora.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.flora.app.data.Settings
import com.flora.app.data.dataStore
import com.flora.app.databinding.ActivityWeatherBinding
import com.flora.app.util.Config
import com.flora.app.util.Util
import com.flora.app.util.WeatherApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WeatherActivity : AppCompatActivity() {
    private lateinit var b: ActivityWeatherBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityWeatherBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        lifecycleScope.launch {
            val city = dataStore.data.first()[Settings.CITY]?.ifBlank { null } ?: Config.DEFAULT_CITY
            try {
                val w = withContext(Dispatchers.IO) { WeatherApi.fetch(city) }
                b.tvCity.text = "📍 ${w.city}"
                b.tvTemp.text = "${w.temp.toInt()}°C"
                b.tvDesc.text = "${Util.weatherText(w.code)}\nMin ${w.tMin.toInt()}° / Max ${w.tMax.toInt()}° · Humidité ${w.humidity} % · Vent ${w.wind.toInt()} km/h"
                b.tvAdvice.text = Util.weatherAdvice(w.temp, w.humidity, w.precip, w.wind, w.tMax, w.tMin)
            } catch (e: IllegalArgumentException) {
                b.tvCity.text = "Ville introuvable : $city"
                b.tvAdvice.text = "Modifiez votre ville dans Profil et paramètres."
            } catch (e: Exception) {
                b.tvCity.text = "Météo indisponible"
                b.tvAdvice.text = "Vérifiez votre connexion internet."
            }
            b.progress.visibility = View.GONE
        }
    }
}
