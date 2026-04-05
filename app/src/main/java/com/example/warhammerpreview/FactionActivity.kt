package com.example.warhammerpreview

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.example.warhammerpreview.util.FactionLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FactionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FACTION_NAME = "faction_name"
        const val EXTRA_HAS_CLASSIC = "has_classic"
        const val EXTRA_HAS_SPEARHEAD = "has_spearhead"
        const val EXTRA_ALLIANCE = "alliance"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val factionName = intent.getStringExtra(EXTRA_FACTION_NAME) ?: return
        val hasClassic = intent.getBooleanExtra(EXTRA_HAS_CLASSIC, false)
        val hasSpearhead = intent.getBooleanExtra(EXTRA_HAS_SPEARHEAD, false)
        val alliance = intent.getStringExtra(EXTRA_ALLIANCE) ?: ""

        // Toujours afficher le layout avec l'image de fond
        setContentView(R.layout.activity_faction)

        val tvFactionTitle = findViewById<TextView>(R.id.tvFactionTitle)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val cardClassic = findViewById<MaterialCardView>(R.id.cardClassic)
        val cardSpearhead = findViewById<MaterialCardView>(R.id.cardSpearhead)
        val ivArmyBackground = findViewById<ImageView>(R.id.ivArmyBackground)

        tvFactionTitle.text = factionName
        btnBack.setOnClickListener { finish() }

        // Masquer les cartes non disponibles
        cardClassic.visibility = if (hasClassic) android.view.View.VISIBLE else android.view.View.GONE
        cardSpearhead.visibility = if (hasSpearhead) android.view.View.VISIBLE else android.view.View.GONE

        // Charger army.png en arrière-plan
        val armyImagePath = FactionLoader.armyImagePath(factionName, alliance)
        lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                FactionLoader.loadBitmap(this@FactionActivity, armyImagePath)
            }
            bitmap?.let { ivArmyBackground.setImageBitmap(it) }
        }

        cardClassic.setOnClickListener { launchClassic(factionName, alliance) }
        cardSpearhead.setOnClickListener { launchSpearhead(factionName, alliance) }
    }

    private fun launchClassic(factionName: String, alliance: String) {
        val intent = Intent(this, UnitListActivity::class.java).apply {
            putExtra(UnitListActivity.EXTRA_FACTION_NAME, factionName)
            putExtra(UnitListActivity.EXTRA_MODE, "classic")
            putExtra(UnitListActivity.EXTRA_ALLIANCE, alliance)
        }
        startActivity(intent)
    }

    private fun launchSpearhead(factionName: String, alliance: String) {
        val intent = Intent(this, SpearheadListActivity::class.java).apply {
            putExtra(SpearheadListActivity.EXTRA_FACTION_NAME, factionName)
            putExtra(SpearheadListActivity.EXTRA_ALLIANCE, alliance)
        }
        startActivity(intent)
    }
}
