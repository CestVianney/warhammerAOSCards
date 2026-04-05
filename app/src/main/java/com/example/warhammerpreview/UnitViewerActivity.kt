package com.example.warhammerpreview

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.warhammerpreview.adapter.CardPagerAdapter
import com.example.warhammerpreview.adapter.ThumbnailAdapter

class UnitViewerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ASSET_PATHS = "asset_paths"
        const val EXTRA_DISPLAY_NAMES = "display_names"
        const val EXTRA_START_POSITION = "start_position"
        const val EXTRA_TITLE = "title"
        const val EXTRA_PRIORITY_COUNT = "priority_count"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unit_viewer)

        val assetPaths = intent.getStringArrayListExtra(EXTRA_ASSET_PATHS) ?: return
        val displayNames = intent.getStringArrayListExtra(EXTRA_DISPLAY_NAMES) ?: return
        val startPosition = intent.getIntExtra(EXTRA_START_POSITION, 0)
        val priorityCount = intent.getIntExtra(EXTRA_PRIORITY_COUNT, 0)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val tvUnitName = findViewById<TextView>(R.id.tvUnitName)
        val tvCounter = findViewById<TextView>(R.id.tvCounter)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val rvThumbnails = findViewById<RecyclerView>(R.id.rvThumbnails)

        btnBack.setOnClickListener { finish() }

        // Adapter principal
        viewPager.adapter = CardPagerAdapter(assetPaths)

        // Adapter miniatures
        val thumbnailAdapter = ThumbnailAdapter(assetPaths, priorityCount) { position ->
            viewPager.setCurrentItem(position, true)
        }
        rvThumbnails.layoutManager = LinearLayoutManager(this)
        rvThumbnails.adapter = thumbnailAdapter

        // Synchronisation ViewPager → barre latérale
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                tvUnitName.text = displayNames[position]
                tvCounter.text = getString(R.string.card_counter, position + 1, assetPaths.size)
                thumbnailAdapter.setSelected(position)
                (rvThumbnails.layoutManager as LinearLayoutManager)
                    .scrollToPositionWithOffset(position, rvThumbnails.height / 2 - 40)
            }
        })

        viewPager.setCurrentItem(startPosition, false)
        tvUnitName.text = displayNames[startPosition]
        tvCounter.text = getString(R.string.card_counter, startPosition + 1, assetPaths.size)
        thumbnailAdapter.setSelected(startPosition)
    }
}
