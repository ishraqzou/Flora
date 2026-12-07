package com.flora.app

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.flora.app.data.FloraDatabase
import com.flora.app.data.Plant
import com.flora.app.data.Reminder
import com.flora.app.databinding.ActivityRemindersBinding
import com.flora.app.databinding.ItemReminderBinding
import com.flora.app.util.SimpleAdapter
import com.flora.app.util.Util
import com.flora.app.util.toast
import com.flora.app.worker.Scheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class RemindersActivity : AppCompatActivity() {
    private lateinit var b: ActivityRemindersBinding
    private var plants: List<Plant> = emptyList()
    private val cal: Calendar = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1); set(Calendar.SECOND, 0) }
    private val dao by lazy { FloraDatabase.get(this).dao() }

    private val adapter = SimpleAdapter<Reminder, ItemReminderBinding>(ItemReminderBinding::inflate) { ib, r ->
        ib.tvTitle.text = "🌿 ${r.plantName}"
        ib.tvDetail.text = "${r.type}\nFréquence : ${Util.freqLabel(r.frequencyDays)}\nProchain rappel : ${Util.dateTime(r.nextTime)}"
        val finished = r.done || !r.active
        ib.tvStatus.text = if (finished) "Terminé" else "Actif"
        ib.btnDone.visibility = if (finished) View.GONE else View.VISIBLE
        ib.btnReact.visibility = if (finished) View.VISIBLE else View.GONE

        ib.btnDone.setOnClickListener {
            Scheduler.cancel(this, r.id)
            lifecycleScope.launch { dao.updateReminder(r.copy(active = false, done = true)) }
        }
        ib.btnReact.setOnClickListener {
            val now = System.currentTimeMillis()
            val next = if (r.nextTime > now) r.nextTime else now + maxOf(1, r.frequencyDays) * Util.DAY
            val upd = r.copy(active = true, done = false, nextTime = next)
            lifecycleScope.launch { dao.updateReminder(upd); Scheduler.schedule(this@RemindersActivity, upd) }
        }
        ib.btnDel.setOnClickListener {
            Scheduler.cancel(this, r.id)
            lifecycleScope.launch { dao.deleteReminder(r) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRemindersBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter
        b.spType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Util.reminderTypes)
        b.spFreq.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Util.frequencies.map { it.first })
        updateButtons()
        b.btnDate.setOnClickListener { Util.pickDate(this, cal) { updateButtons() } }
        b.btnTime.setOnClickListener { Util.pickTime(this, cal) { updateButtons() } }

        val preselect = intent.getLongExtra("plantId", -1)
        lifecycleScope.launch {
            plants = dao.allPlants().first()
            b.spPlant.adapter = ArrayAdapter(this@RemindersActivity, android.R.layout.simple_spinner_dropdown_item, plants.map { it.name })
            val idx = plants.indexOfFirst { it.id == preselect }
            if (idx >= 0) b.spPlant.setSelection(idx)
            if (plants.isEmpty()) toast("Ajoutez d'abord une plante")
        }

        b.btnAdd.setOnClickListener {
            if (plants.isEmpty()) { toast("Ajoutez d'abord une plante"); return@setOnClickListener }
            if (cal.timeInMillis <= System.currentTimeMillis()) { toast("Choisissez une date future"); return@setOnClickListener }
            val p = plants[b.spPlant.selectedItemPosition]
            val r = Reminder(plantId = p.id, plantName = p.name, type = b.spType.selectedItem as String,
                frequencyDays = Util.frequencies[b.spFreq.selectedItemPosition].second, nextTime = cal.timeInMillis)
            lifecycleScope.launch {
                val id = dao.insertReminder(r)
                Scheduler.schedule(this@RemindersActivity, r.copy(id = id))
                toast("Rappel ajouté ⏰")
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.allReminders().collect {
                    adapter.items = it
                    b.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun updateButtons() {
        b.btnDate.text = Util.date(cal.timeInMillis)
        b.btnTime.text = String.format("%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }
}
