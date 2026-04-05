package com.example.warhammerpreview

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.adapter.UnitListAdapter
import com.example.warhammerpreview.util.FactionLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UnitListActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FACTION_NAME = "faction_name"
        const val EXTRA_MODE = "mode"
        // Pour le mode spearhead, on reçoit aussi le nom du deck
        const val EXTRA_DECK_NAME = "deck_name"
        const val EXTRA_ALLIANCE = "alliance"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unit_list)

        val factionName = intent.getStringExtra(EXTRA_FACTION_NAME) ?: return
        val mode = intent.getStringExtra(EXTRA_MODE) ?: "classic"
        val deckName = intent.getStringExtra(EXTRA_DECK_NAME)
        val alliance = intent.getStringExtra(EXTRA_ALLIANCE) ?: ""

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvCount = findViewById<TextView>(R.id.tvCount)
        val rvUnits = findViewById<RecyclerView>(R.id.rvUnits)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val ivArmyBackground = findViewById<ImageView>(R.id.ivArmyBackground)

        btnBack.setOnClickListener { finish() }

        // Charger army.png en fond
        lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                FactionLoader.loadBitmap(this@UnitListActivity, FactionLoader.armyImagePath(factionName, alliance))
            }
            bitmap?.let { ivArmyBackground.setImageBitmap(it) }
        }

        // Charger les fiches selon le mode
        val fileNames: List<String>
        val assetPaths: List<String>
        var priorityCount = 0

        if (mode == "spearhead" && deckName != null) {
            tvTitle.text = deckName
            fileNames = FactionLoader.loadSpearheadCards(this, factionName, deckName, alliance)
            assetPaths = fileNames.map { FactionLoader.spearheadCardPath(factionName, deckName, it, alliance) }
            priorityCount = FactionLoader.countPriorityCards(fileNames)
        } else {
            tvTitle.text = factionName
            fileNames = FactionLoader.loadClassicCards(this, factionName, alliance)
            assetPaths = fileNames.map { FactionLoader.classicCardPath(factionName, it, alliance) }
        }

        val displayNames = fileNames.map { FactionLoader.fileNameToDisplayName(it) }
        tvCount.text = getString(R.string.unit_count, fileNames.size)

        if (fileNames.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rvUnits.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rvUnits.visibility = View.VISIBLE

            rvUnits.layoutManager = LinearLayoutManager(this)
            rvUnits.adapter = UnitListAdapter(assetPaths, displayNames) { position ->
                val intent = Intent(this, UnitViewerActivity::class.java).apply {
                    putStringArrayListExtra(UnitViewerActivity.EXTRA_ASSET_PATHS, ArrayList(assetPaths))
                    putStringArrayListExtra(UnitViewerActivity.EXTRA_DISPLAY_NAMES, ArrayList(displayNames))
                    putExtra(UnitViewerActivity.EXTRA_START_POSITION, position)
                    putExtra(UnitViewerActivity.EXTRA_PRIORITY_COUNT, priorityCount)
                }
                startActivity(intent)
            }
        }
    }
}
