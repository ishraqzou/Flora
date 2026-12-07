package com.flora.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.flora.app.data.FloraDatabase
import com.flora.app.data.Plant
import com.flora.app.databinding.ActivityPlantListBinding
import com.flora.app.databinding.ItemPlantBinding
import com.flora.app.util.SimpleAdapter
import com.flora.app.util.Util
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class PlantListActivity : AppCompatActivity() {
    private lateinit var b: ActivityPlantListBinding
    private var all: List<Plant> = emptyList()
    private var category = "Tous"
    private var query = ""

    private val adapter = SimpleAdapter<Plant, ItemPlantBinding>(ItemPlantBinding::inflate) { ib, p ->
        ib.tvName.text = p.name
        ib.tvSub.text = "${p.category} · planté le ${Util.date(p.plantingDate)}"
        if (p.photoUri != null) ib.iv.load(Uri.parse(p.photoUri)) else ib.iv.setImageResource(R.drawable.ic_leaf)
        ib.root.setOnClickListener {
            startActivity(Intent(this, PlantDetailActivity::class.java).putExtra("id", p.id))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityPlantListBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter

        for (c in listOf("Tous") + Util.categories) {
            b.chips.addView(Chip(this).apply {
                text = c; isCheckable = true; isChecked = c == "Tous"
                setOnClickListener { category = c; refresh() }
            })
        }
        b.etSearch.doAfterTextChanged { query = it?.toString().orEmpty(); refresh() }
        b.btnAdd.setOnClickListener { startActivity(Intent(this, AddPlantActivity::class.java)) }

        val dao = FloraDatabase.get(this).dao()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.allPlants().collect { all = it; refresh() }
            }
        }
    }

    private fun refresh() {
        val list = all.filter {
            (category == "Tous" || it.category == category) && it.name.contains(query, ignoreCase = true)
        }
        adapter.items = list
        b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }
}
