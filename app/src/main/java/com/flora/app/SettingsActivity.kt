package com.flora.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.lifecycleScope
import com.flora.app.data.Settings
import com.flora.app.data.dataStore
import com.flora.app.databinding.ActivitySettingsBinding
import com.flora.app.util.Config
import com.flora.app.util.toast
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {
    private lateinit var b: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        lifecycleScope.launch {
            val p = dataStore.data.first()
            b.etName.setText(p[Settings.NAME].orEmpty())
            b.etCity.setText(p[Settings.CITY] ?: Config.DEFAULT_CITY)
            b.swNotif.isChecked = p[Settings.NOTIF] ?: true
        }
        b.btnSave.setOnClickListener {
            lifecycleScope.launch {
                dataStore.edit {
                    it[Settings.NAME] = b.etName.text.toString().trim()
                    it[Settings.CITY] = b.etCity.text.toString().trim()
                    it[Settings.NOTIF] = b.swNotif.isChecked
                }
                toast("Paramètres enregistrés ✅")
                finish()
            }
        }
    }
}
