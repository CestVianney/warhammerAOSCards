package com.example.warhammerpreview.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.warhammerpreview.R
import com.example.warhammerpreview.util.FactionLoader
import kotlinx.coroutines.*

class ThumbnailAdapter(
    private val assetPaths: List<String>,
    private val priorityCount: Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_THUMBNAIL = 0
        private const val TYPE_DIVIDER = 1
    }

    private var selectedPosition: Int = 0

    // Position du séparateur dans la liste d'items (après les prioritaires, seulement si > 0 et < total)
    private val dividerIndex: Int get() =
        if (priorityCount > 0 && priorityCount < assetPaths.size) priorityCount else -1

    // Convertit une position d'item (avec séparateur) en index dans assetPaths
    private fun assetIndexForItem(itemPosition: Int): Int {
        return if (dividerIndex >= 0 && itemPosition > dividerIndex) itemPosition - 1 else itemPosition
    }

    // Convertit un index assetPaths en position d'item (avec séparateur)
    fun itemPositionForAsset(assetIndex: Int): Int {
        return if (dividerIndex >= 0 && assetIndex >= dividerIndex) assetIndex + 1 else assetIndex
    }

    override fun getItemCount(): Int =
        assetPaths.size + if (dividerIndex >= 0) 1 else 0

    override fun getItemViewType(position: Int): Int =
        if (position == dividerIndex) TYPE_DIVIDER else TYPE_THUMBNAIL

    // --- ViewHolders ---

    class ThumbnailViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivThumbnail: ImageView = view.findViewById(R.id.ivThumbnail)
        val viewSelectedIndicator: View = view.findViewById(R.id.viewSelectedIndicator)
        var loadJob: Job? = null
    }

    class DividerViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_DIVIDER) {
            DividerViewHolder(inflater.inflate(R.layout.item_thumbnail_divider, parent, false))
        } else {
            ThumbnailViewHolder(inflater.inflate(R.layout.item_thumbnail, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is DividerViewHolder) return

        holder as ThumbnailViewHolder
        val assetIndex = assetIndexForItem(position)

        holder.ivThumbnail.setImageBitmap(null)
        holder.loadJob?.cancel()
        holder.loadJob = CoroutineScope(Dispatchers.Main).launch {
            val bitmap = withContext(Dispatchers.IO) {
                FactionLoader.loadBitmap(holder.itemView.context, assetPaths[assetIndex])
            }
            holder.ivThumbnail.setImageBitmap(bitmap)
        }

        holder.viewSelectedIndicator.visibility =
            if (assetIndex == selectedPosition) View.VISIBLE else View.INVISIBLE
        holder.itemView.alpha = if (assetIndex == selectedPosition) 1f else 0.45f

        holder.itemView.setOnClickListener { onClick(assetIndex) }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is ThumbnailViewHolder) holder.loadJob?.cancel()
    }

    fun setSelected(assetIndex: Int) {
        val previousItem = itemPositionForAsset(selectedPosition)
        selectedPosition = assetIndex
        val newItem = itemPositionForAsset(assetIndex)
        notifyItemChanged(previousItem)
        notifyItemChanged(newItem)
    }
}
