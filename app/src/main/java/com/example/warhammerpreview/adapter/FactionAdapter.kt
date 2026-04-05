package com.example.warhammerpreview.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.R
import com.example.warhammerpreview.model.Faction
import com.example.warhammerpreview.util.FactionLoader
import kotlinx.coroutines.*

class FactionAdapter(
    factions: List<Faction>,
    private val onClick: (Faction) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_FACTION = 1

        private val ALLIANCE_ASSET_PATHS = mapOf(
            "Order"       to "alliances/order.png",
            "Chaos"       to "alliances/chaos.png",
            "Death"       to "alliances/death.png",
            "Destruction" to "alliances/destruction.png"
        )
    }

    // Construit la liste d'items : un header par changement d'alliance, puis les factions
    sealed class Item {
        data class Header(val alliance: String) : Item()
        data class FactionItem(val faction: Faction) : Item()
    }

    private val items: List<Item> = buildList {
        var currentAlliance: String? = null
        for (faction in factions) {
            if (faction.alliance != currentAlliance) {
                if (faction.alliance.isNotEmpty()) add(Item.Header(faction.alliance))
                currentAlliance = faction.alliance
            }
            add(Item.FactionItem(faction))
        }
    }

    // --- ViewHolders ---

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAllianceName: TextView = view.findViewById(R.id.tvAllianceName)
    }

    class FactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivArmyBackground: ImageView = view.findViewById(R.id.ivArmyBackground)
        val ivAllianceLogo: ImageView = view.findViewById(R.id.ivAllianceLogo)
        val tvFactionName: TextView = view.findViewById(R.id.tvFactionName)
        val tvUnitCount: TextView = view.findViewById(R.id.tvUnitCount)
        var armyJob: Job? = null
        var allianceJob: Job? = null
    }

    override fun getItemViewType(position: Int) =
        if (items[position] is Item.Header) TYPE_HEADER else TYPE_FACTION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(inflater.inflate(R.layout.item_alliance_header, parent, false))
        } else {
            FactionViewHolder(inflater.inflate(R.layout.item_faction, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is Item.Header -> (holder as HeaderViewHolder).tvAllianceName.text = item.alliance

            is Item.FactionItem -> {
                holder as FactionViewHolder
                val faction = item.faction

                holder.tvFactionName.text = faction.name
                val modes = mutableListOf<String>()
                if (faction.hasClassic) modes.add("Classic")
                if (faction.hasSpearhead) modes.add("Spearhead")
                holder.tvUnitCount.text = modes.joinToString(" · ")

                holder.ivArmyBackground.setImageBitmap(null)
                holder.ivAllianceLogo.setImageResource(R.drawable.ic_alliance_placeholder)

                holder.armyJob?.cancel()
                holder.armyJob = CoroutineScope(Dispatchers.Main).launch {
                    val bitmap = withContext(Dispatchers.IO) {
                        FactionLoader.loadBitmap(
                            holder.itemView.context,
                            FactionLoader.armyImagePath(faction.name, faction.alliance)
                        )
                    }
                    holder.ivArmyBackground.setImageBitmap(bitmap)
                }

                val alliancePath = ALLIANCE_ASSET_PATHS[faction.alliance]
                if (alliancePath != null) {
                    holder.allianceJob?.cancel()
                    holder.allianceJob = CoroutineScope(Dispatchers.Main).launch {
                        val bitmap = withContext(Dispatchers.IO) {
                            FactionLoader.loadBitmap(holder.itemView.context, alliancePath)
                        }
                        holder.ivAllianceLogo.setImageBitmap(bitmap)
                    }
                }

                holder.itemView.setOnClickListener { onClick(faction) }
            }
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is FactionViewHolder) {
            holder.armyJob?.cancel()
            holder.allianceJob?.cancel()
        }
    }

    override fun getItemCount() = items.size
}
