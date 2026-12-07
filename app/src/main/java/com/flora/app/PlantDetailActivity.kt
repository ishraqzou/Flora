package com.flora.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.flora.app.data.FloraDatabase
import com.flora.app.data.JournalEntry
import com.flora.app.data.Plant
import com.flora.app.databinding.ActivityPlantDetailBinding
import com.flora.app.util.Util
import com.flora.app.util.toast
import com.flora.app.worker.Scheduler
import kotlinx.coroutines.launch

class PlantDetailActivity : AppCompatActivity() {
    private lateinit var b: ActivityPlantDetailBinding
    private var plant: Plant? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityPlantDetailBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val id = intent.getLongExtra("id", -1)
        val dao = FloraDatabase.get(this).dao()

        lifecycleScope.launch {
            val p = dao.getPlant(id) ?: run { finish(); return@launch }
            plant = p
            b.tvName.text = p.name
            if (p.photoUri != null) b.ivPhoto.load(Uri.parse(p.photoUri)) else b.ivPhoto.setImageResource(R.drawable.ic_leaf)
            b.tvInfo.text = "🌱 Informations générales\n\nCatégorie : ${p.category}\n📅 Date de plantation : ${Util.date(p.plantingDate)}" +
                "\n📝 Notes : ${p.notes.ifBlank { "—" }}"
            b.tvCare.text = "💧 Entretien et environnement\n\n" + Util.careInfo(p.category).joinToString("\n")
            b.tvTips.text = "✨ Conseils d'entretien\n\n" + Util.careTips(p.category).joinToString("\n") { "• $it" }
        }

        b.btnWater.setOnClickListener {
            val p = plant ?: return@setOnClickListener
            lifecycleScope.launch {
                dao.insertJournal(JournalEntry(plantId = p.id, plantName = p.name,
                    date = System.currentTimeMillis(), activity = "Arrosage effectué"))
                toast("Arrosage enregistré 💧")
            }
        }
        b.btnRemind.setOnClickListener {
            startActivity(Intent(this, RemindersActivity::class.java).putExtra("plantId", id))
        }
        b.btnDelete.setOnClickListener {
            val p = plant ?: return@setOnClickListener
            AlertDialog.Builder(this).setTitle("Supprimer ${p.name} ?")
                .setMessage("Ses rappels, son suivi et son journal seront aussi supprimés.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer") { _, _ ->
                    lifecycleScope.launch {
                        dao.remindersOfPlant(p.id).forEach { Scheduler.cancel(this@PlantDetailActivity, it.id) }
                        dao.deleteRemindersOfPlant(p.id)
                        dao.deleteGrowthOfPlant(p.id)
                        dao.deleteJournalOfPlant(p.id)
                        dao.deletePlant(p)
                        finish()
                    }
                }.show()
        }
    }
}
