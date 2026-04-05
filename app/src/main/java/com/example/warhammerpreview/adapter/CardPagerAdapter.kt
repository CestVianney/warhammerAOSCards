package com.example.warhammerpreview.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.R
import com.example.warhammerpreview.util.FactionLoader
import kotlinx.coroutines.*

class CardPagerAdapter(
    private val assetPaths: List<String>
) : RecyclerView.Adapter<CardPagerAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFullCard: ImageView = view.findViewById(R.id.ivFullCard)
        var loadJob: Job? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_card_page, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.ivFullCard.setImageBitmap(null)

        holder.loadJob?.cancel()
        holder.loadJob = CoroutineScope(Dispatchers.Main).launch {
            val bitmap = withContext(Dispatchers.IO) {
                FactionLoader.loadBitmap(holder.itemView.context, assetPaths[position])
            }
            holder.ivFullCard.setImageBitmap(bitmap)
        }
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        holder.loadJob?.cancel()
    }

    override fun getItemCount() = assetPaths.size
}
