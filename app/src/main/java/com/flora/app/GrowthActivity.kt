package com.flora.app

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.flora.app.data.FloraDatabase
import com.flora.app.data.GrowthEntry
import com.flora.app.data.JournalEntry
import com.flora.app.data.Plant
import com.flora.app.databinding.ActivityGrowthBinding
import com.flora.app.databinding.ItemRowBinding
import com.flora.app.util.SimpleAdapter
import com.flora.app.util.Util
import com.flora.app.util.toast
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class GrowthActivity : AppCompatActivity() {
    private lateinit var b: ActivityGrowthBinding
    private var plants: List<Plant> = emptyList()
    private var photo: String? = null
    private var job: Job? = null
    private val cal = Calendar.getInstance()
    private val dao by lazy { FloraDatabase.get(this).dao() }

    private val adapter = SimpleAdapter<GrowthEntry, ItemRowBinding>(ItemRowBinding::inflate) { ib, g ->
        ib.tvTitle.text = "${Util.date(g.date)} — ${g.heightCm} cm"
        ib.tvSub.text = g.observation.ifBlank { "Pas d'observation" }
    }

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photo = Util.copyToInternal(this, uri)
            photo?.let { b.ivPhoto.visibility = View.VISIBLE; b.ivPhoto.load(Uri.parse(it)) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityGrowthBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter
        b.btnDate.text = "📅 " + Util.date(cal.timeInMillis)
        b.btnDate.setOnClickListener { Util.pickDate(this, cal) { b.btnDate.text = "📅 " + Util.date(cal.timeInMillis) } }
        b.btnPhoto.setOnClickListener { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

        lifecycleScope.launch {
            plants = dao.allPlants().first()
            b.spPlant.adapter = ArrayAdapter(this@GrowthActivity, android.R.layout.simple_spinner_dropdown_item, plants.map { it.name })
            if (plants.isEmpty()) toast("Ajoutez d'abord une plante")
        }
        b.spPlant.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = observe(pos)
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        b.btnSave.setOnClickListener {
            if (plants.isEmpty()) { toast("Ajoutez d'abord une plante"); return@setOnClickListener }
            val h = b.etHeight.text.toString().replace(',', '.').toFloatOrNull()
            if (h == null) { b.etHeight.error = "Taille invalide"; return@setOnClickListener }
            val p = plants[b.spPlant.selectedItemPosition]
            lifecycleScope.launch {
                dao.insertGrowth(GrowthEntry(plantId = p.id, date = cal.timeInMillis, heightCm = h,
                    photoUri = photo, observation = b.etObs.text.toString().trim()))
                dao.insertJournal(JournalEntry(plantId = p.id, plantName = p.name, date = System.currentTimeMillis(),
                    activity = "Croissance enregistrée", details = "$h cm"))
                b.etHeight.setText(""); b.etObs.setText(""); photo = null; b.ivPhoto.visibility = View.GONE
                toast("Suivi enregistré 📈")
            }
        }
    }

    private fun observe(pos: Int) {
        val p = plants.getOrNull(pos) ?: return
        job?.cancel()
        job = lifecycleScope.launch {
            dao.growthFor(p.id).collect { list ->
                adapter.items = list.reversed()
                drawChart(list)
            }
        }
    }

    private fun drawChart(list: List<GrowthEntry>) {
        val chart = b.chart
        if (list.isEmpty()) { chart.clear(); chart.setNoDataText("Aucune donnée"); return }
        val green = ContextCompat.getColor(this, R.color.flora_dark)
        val ds = LineDataSet(list.mapIndexed { i, g -> Entry(i.toFloat(), g.heightCm) }, "Taille (cm)").apply {
            color = green; setCircleColor(green); lineWidth = 2.5f; valueTextSize = 10f
        }
        chart.data = LineData(ds)
        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM; granularity = 1f
            valueFormatter = IndexAxisValueFormatter(list.map { Util.date(it.date).substring(0, 5) })
        }
        chart.axisRight.isEnabled = false
        chart.description.isEnabled = false
        chart.setNoDataTextColor(Color.GRAY)
        chart.invalidate()
    }
}
