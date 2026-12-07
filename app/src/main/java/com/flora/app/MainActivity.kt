package com.flora.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.flora.app.data.Settings
import com.flora.app.data.dataStore
import com.flora.app.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        fun go(c: Class<*>) = startActivity(Intent(this, c))
        b.btnPlants.setOnClickListener { go(PlantListActivity::class.java) }
        b.btnJournal.setOnClickListener { go(JournalActivity::class.java) }
        b.btnGrowth.setOnClickListener { go(GrowthActivity::class.java) }
        b.btnReminders.setOnClickListener { go(RemindersActivity::class.java) }
        b.btnDiagnosis.setOnClickListener { go(DiagnosisActivity::class.java) }
        b.btnWeather.setOnClickListener { go(WeatherActivity::class.java) }
        b.btnSettings.setOnClickListener { go(SettingsActivity::class.java) }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val name = dataStore.data.first()[Settings.NAME].orEmpty()
            b.tvHello.text = if (name.isBlank()) "Bonjour ! 🌿" else "Bonjour $name ! 🌿"
        }
    }
}
