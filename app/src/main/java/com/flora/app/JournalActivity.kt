package com.flora.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.flora.app.data.FloraDatabase
import com.flora.app.data.JournalEntry
import com.flora.app.databinding.ActivityJournalBinding
import com.flora.app.databinding.ItemRowBinding
import com.flora.app.util.SimpleAdapter
import com.flora.app.util.Util
import kotlinx.coroutines.launch

class JournalActivity : AppCompatActivity() {
    private lateinit var b: ActivityJournalBinding

    private val adapter = SimpleAdapter<JournalEntry, ItemRowBinding>(ItemRowBinding::inflate) { ib, j ->
        ib.tvTitle.text = "🌿 ${j.plantName} — ${j.activity}"
        ib.tvSub.text = Util.dateTime(j.date) + if (j.details.isNotBlank()) "\n${j.details}" else ""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityJournalBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter
        val dao = FloraDatabase.get(this).dao()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.allJournal().collect {
                    adapter.items = it
                    b.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
