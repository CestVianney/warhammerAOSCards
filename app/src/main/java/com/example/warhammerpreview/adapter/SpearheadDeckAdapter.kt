package com.example.warhammerpreview.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.R

class SpearheadDeckAdapter(
    private val deckNames: List<String>,
    private val cardCounts: List<Int>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<SpearheadDeckAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDeckName: TextView = view.findViewById(R.id.tvDeckName)
        val tvCardCount: TextView = view.findViewById(R.id.tvCardCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_spearhead_deck, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvDeckName.text = deckNames[position]
        holder.tvCardCount.text = holder.itemView.context.getString(
            R.string.unit_count, cardCounts[position]
        )
        holder.itemView.setOnClickListener { onClick(deckNames[position]) }
    }

    override fun getItemCount() = deckNames.size
}

