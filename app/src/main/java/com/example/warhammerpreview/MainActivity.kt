package com.example.warhammerpreview

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.adapter.FactionAdapter
import com.example.warhammerpreview.util.FactionLoader

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rvFactions = findViewById<RecyclerView>(R.id.rvFactions)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)

        val factions = FactionLoader.loadFactions(this)

        if (factions.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rvFactions.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rvFactions.visibility = View.VISIBLE

            rvFactions.layoutManager = LinearLayoutManager(this)
            rvFactions.adapter = FactionAdapter(factions) { faction ->
                val intent = Intent(this, FactionActivity::class.java).apply {
                    putExtra(FactionActivity.EXTRA_FACTION_NAME, faction.name)
                    putExtra(FactionActivity.EXTRA_HAS_CLASSIC, faction.hasClassic)
                    putExtra(FactionActivity.EXTRA_HAS_SPEARHEAD, faction.hasSpearhead)
                    putExtra(FactionActivity.EXTRA_ALLIANCE, faction.alliance)
                }
                startActivity(intent)
            }
        }
    }
}
