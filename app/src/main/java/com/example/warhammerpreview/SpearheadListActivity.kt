package com.example.warhammerpreview

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.adapter.SpearheadDeckAdapter
import com.example.warhammerpreview.util.FactionLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SpearheadListActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FACTION_NAME = "faction_name"
        const val EXTRA_ALLIANCE = "alliance"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_spearhead_list)

        val factionName = intent.getStringExtra(EXTRA_FACTION_NAME) ?: return
        val alliance = intent.getStringExtra(EXTRA_ALLIANCE) ?: ""

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvCount = findViewById<TextView>(R.id.tvCount)
        val rvDecks = findViewById<RecyclerView>(R.id.rvDecks)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val ivArmyBackground = findViewById<ImageView>(R.id.ivArmyBackground)

        tvTitle.text = "$factionName — Spearhead"
        btnBack.setOnClickListener { finish() }

        // Charger army.png en fond
        lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                FactionLoader.loadBitmap(this@SpearheadListActivity, FactionLoader.armyImagePath(factionName, alliance))
            }
            bitmap?.let { ivArmyBackground.setImageBitmap(it) }
        }

        val deckNames = FactionLoader.loadSpearheadDecks(this, factionName, alliance)
        val cardCounts = deckNames.map {
            FactionLoader.loadSpearheadCards(this, factionName, it, alliance).size
        }

        tvCount.text = getString(R.string.spearhead_count, deckNames.size)

        if (deckNames.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rvDecks.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rvDecks.visibility = View.VISIBLE

            rvDecks.layoutManager = LinearLayoutManager(this)
            rvDecks.adapter = SpearheadDeckAdapter(deckNames, cardCounts) { deckName ->
                val intent = Intent(this, UnitListActivity::class.java).apply {
                    putExtra(UnitListActivity.EXTRA_FACTION_NAME, factionName)
                    putExtra(UnitListActivity.EXTRA_MODE, "spearhead")
                    putExtra(UnitListActivity.EXTRA_DECK_NAME, deckName)
                    putExtra(UnitListActivity.EXTRA_ALLIANCE, alliance)
                }
                startActivity(intent)
            }
        }
    }
}
