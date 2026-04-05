package com.example.warhammerpreview.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.R
import com.example.warhammerpreview.util.FactionLoader
import kotlinx.coroutines.*

class UnitListAdapter(
    private val assetPaths: List<String>,
    private val displayNames: List<String>,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<UnitListAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPreview: ImageView = view.findViewById(R.id.ivPreview)
        val tvUnitName: TextView = view.findViewById(R.id.tvUnitName)
        var loadJob: Job? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_unit, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvUnitName.text = displayNames[position]
        holder.ivPreview.setImageBitmap(null)

        holder.loadJob?.cancel()
        holder.loadJob = CoroutineScope(Dispatchers.Main).launch {
            val bitmap = withContext(Dispatchers.IO) {
                FactionLoader.loadThumbnail(holder.itemView.context, assetPaths[position])
            }
            holder.ivPreview.setImageBitmap(bitmap)
        }

        holder.itemView.setOnClickListener { onClick(position) }
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        holder.loadJob?.cancel()
    }

    override fun getItemCount() = assetPaths.size
}
