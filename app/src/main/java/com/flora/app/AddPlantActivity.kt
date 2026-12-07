package com.flora.app

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.flora.app.data.FloraDatabase
import com.flora.app.data.JournalEntry
import com.flora.app.data.Plant
import com.flora.app.databinding.ActivityAddPlantBinding
import com.flora.app.util.Util
import com.flora.app.util.toast
import kotlinx.coroutines.launch
import java.util.Calendar

class AddPlantActivity : AppCompatActivity() {
    private lateinit var b: ActivityAddPlantBinding
    private var photo: String? = null
    private val cal = Calendar.getInstance()

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photo = Util.copyToInternal(this, uri)
            photo?.let { b.ivPhoto.load(Uri.parse(it)) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityAddPlantBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        b.spCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Util.categories)
        b.btnDate.text = Util.date(cal.timeInMillis)
        b.btnDate.setOnClickListener { Util.pickDate(this, cal) { b.btnDate.text = Util.date(cal.timeInMillis) } }
        b.btnPhoto.setOnClickListener {
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString().trim()
            if (name.isEmpty()) { b.etName.error = "Nom obligatoire"; return@setOnClickListener }
            val plant = Plant(
                name = name, category = b.spCategory.selectedItem as String,
                plantingDate = cal.timeInMillis, notes = b.etNotes.text.toString().trim(), photoUri = photo
            )
            lifecycleScope.launch {
                val dao = FloraDatabase.get(this@AddPlantActivity).dao()
                val id = dao.insertPlant(plant)
                dao.insertJournal(JournalEntry(plantId = id, plantName = name, date = System.currentTimeMillis(),
                    activity = "Plante ajoutée", details = plant.category))
                toast("Plante ajoutée 🌱")
                finish()
            }
        }
    }
}
