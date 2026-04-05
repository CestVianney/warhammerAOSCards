package com.example.warhammerpreview.model

/**
 * Représente une faction Warhammer.
 * Chaque faction peut avoir un mode classic et/ou spearhead.
 */
data class Faction(
    val name: String,
    val hasClassic: Boolean,
    val hasSpearhead: Boolean,
    val alliance: String = ""
)
