package com.example.warhammerpreview.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.warhammerpreview.model.Faction
import java.io.IOException

/**
 * Utilitaire pour charger les factions et images depuis le dossier assets/factions/.
 *
 * Structure attendue :
 *   assets/factions/
 *     NomFaction/
 *       classic/
 *         unit1.png
 *         unit2.jpg
 *       spearhead/
 *         NomDuDeck/
 *           card1.png
 *           card2.png
 */
object FactionLoader {

    private const val FACTIONS_DIR = "factions"
    private const val CLASSIC_DIR = "classic"
    private const val SPEARHEAD_DIR = "spearhead"

    private val IMAGE_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "bmp")

    /**
     * Retourne la liste des factions trouvées dans assets/factions/.
     * Supporte deux structures :
     *   - assets/factions/{Alliance}/{NomFaction}/spearhead|classic/
     *   - assets/factions/{NomFaction}/spearhead|classic/  (ancienne structure)
     */
    fun loadFactions(context: Context): List<Faction> {
        val assetManager = context.assets
        return try {
            val allianceOrder = listOf("Order", "Chaos", "Death", "Destruction")
            val topDirs = assetManager.list(FACTIONS_DIR) ?: emptyArray()
            val factions = mutableListOf<Faction>()

            // Trier : alliances connues dans l'ordre défini, puis les autres alphabétiquement
            val sortedDirs = topDirs.sortedWith(Comparator { a, b ->
                val ia = allianceOrder.indexOfFirst { it.equals(a, ignoreCase = true) }
                val ib = allianceOrder.indexOfFirst { it.equals(b, ignoreCase = true) }
                when {
                    ia >= 0 && ib >= 0 -> ia - ib
                    ia >= 0 -> -1
                    ib >= 0 -> 1
                    else -> a.compareTo(b)
                }
            })

            for (entry in sortedDirs) {
                val entryPath = "$FACTIONS_DIR/$entry"
                val subEntries = assetManager.list(entryPath) ?: emptyArray()

                // Est-ce un dossier d'alliance ? (contient des sous-dossiers faction, pas de classic/spearhead direct)
                // On ignore army.png qui peut être présent à la racine d'une faction
                val isAlliance = CLASSIC_DIR !in subEntries && SPEARHEAD_DIR !in subEntries
                        && subEntries.none { it.equals("army.png", ignoreCase = true) }

                if (isAlliance) {
                    // Parcourir les factions à l'intérieur de l'alliance
                    for (factionName in subEntries.sorted()) {
                        val factionPath = "$entryPath/$factionName"
                        val factionSubDirs = assetManager.list(factionPath) ?: emptyArray()
                        val hasClassic = CLASSIC_DIR in factionSubDirs && hasImages(context, "$factionPath/$CLASSIC_DIR")
                        val hasSpearhead = SPEARHEAD_DIR in factionSubDirs && hasSubDirs(context, "$factionPath/$SPEARHEAD_DIR")
                        if (hasClassic || hasSpearhead) {
                            factions.add(Faction(name = factionName, hasClassic = hasClassic, hasSpearhead = hasSpearhead, alliance = entry))
                        }
                    }
                } else {
                    // Ancienne structure directe : entry est le nom de la faction
                    val hasClassic = CLASSIC_DIR in subEntries && hasImages(context, "$entryPath/$CLASSIC_DIR")
                    val hasSpearhead = SPEARHEAD_DIR in subEntries && hasSubDirs(context, "$entryPath/$SPEARHEAD_DIR")
                    if (hasClassic || hasSpearhead) {
                        factions.add(Faction(name = entry, hasClassic = hasClassic, hasSpearhead = hasSpearhead, alliance = ""))
                    }
                }
            }
            factions
        } catch (_: IOException) {
            emptyList()
        }
    }

    /**
     * Retourne la liste des fichiers images dans le dossier classic d'une faction.
     */
    fun loadClassicCards(context: Context, factionName: String, alliance: String = ""): List<String> {
        val path = factionPath(factionName, alliance) + "/$CLASSIC_DIR"
        return try {
            val files = context.assets.list(path) ?: emptyArray()
            files.filter { isImageFile(it) }.sorted()
        } catch (_: IOException) {
            emptyList()
        }
    }

    /**
     * Retourne la liste des noms de decks spearhead pour une faction.
     */
    fun loadSpearheadDecks(context: Context, factionName: String, alliance: String = ""): List<String> {
        val path = factionPath(factionName, alliance) + "/$SPEARHEAD_DIR"
        return try {
            val dirs = context.assets.list(path) ?: emptyArray()
            dirs.filter { hasImages(context, "$path/$it") }.sorted()
        } catch (_: IOException) {
            emptyList()
        }
    }

    /**
     * Retourne la liste des fichiers images dans un deck spearhead,
     * triés dans l'ordre : preview, Battle Traits, abilities, enhancements, puis le reste.
     * illu.png est exclu de la liste.
     */
    fun loadSpearheadCards(context: Context, factionName: String, deckName: String, alliance: String = ""): List<String> {
        val path = factionPath(factionName, alliance) + "/$SPEARHEAD_DIR/$deckName"
        return try {
            val files = context.assets.list(path) ?: emptyArray()
            val filtered = files.filter { isImageFile(it) && it.lowercase() != "illu.png" }
            sortSpearheadCards(filtered)
        } catch (_: IOException) {
            emptyList()
        }
    }

    /**
     * Trie les fichiers spearhead : preview > Battle Traits > abilities > enhancements/enchancements
     * en tête, puis les autres par ordre alphabétique.
     */
    fun sortSpearheadCards(files: List<String>): List<String> {
        val priorityOrder = listOf("preview", "battle traits", "abilities", "enhancements", "enchancements")
        val priority = files.filter { it.substringBeforeLast(".").lowercase() in priorityOrder }
            .sortedBy { priorityOrder.indexOf(it.substringBeforeLast(".").lowercase()) }
        val rest = files.filter { it.substringBeforeLast(".").lowercase() !in priorityOrder }.sorted()
        return priority + rest
    }

    /**
     * Nombre de cartes "prioritaires" en tête de liste (pour afficher la démarcation).
     */
    fun countPriorityCards(files: List<String>): Int {
        val priorityOrder = listOf("preview", "battle traits", "abilities", "enhancements", "enchancements")
        return files.count { it.substringAfterLast("/").substringBeforeLast(".").lowercase() in priorityOrder }
    }

    /**
     * Construit le chemin complet dans assets pour une fiche classic.
     */
    fun classicCardPath(factionName: String, fileName: String, alliance: String = ""): String {
        return factionPath(factionName, alliance) + "/$CLASSIC_DIR/$fileName"
    }

    /**
     * Construit le chemin complet dans assets pour une fiche spearhead.
     */
    fun spearheadCardPath(factionName: String, deckName: String, fileName: String, alliance: String = ""): String {
        return factionPath(factionName, alliance) + "/$SPEARHEAD_DIR/$deckName/$fileName"
    }

    /**
     * Construit le chemin vers army.png à la racine du dossier de l'armée.
     */
    fun armyImagePath(factionName: String, alliance: String = ""): String {
        return factionPath(factionName, alliance) + "/army.png"
    }

    /**
     * Construit le chemin de base d'une faction, en tenant compte de l'alliance.
     */
    private fun factionPath(factionName: String, alliance: String): String {
        return if (alliance.isNotEmpty()) "$FACTIONS_DIR/$alliance/$factionName"
        else "$FACTIONS_DIR/$factionName"
    }

    /**
     * Charge un Bitmap depuis un chemin complet dans assets.
     */
    fun loadBitmap(context: Context, assetPath: String): Bitmap? {
        return try {
            context.assets.open(assetPath).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (_: IOException) {
            null
        }
    }

    /**
     * Charge un Bitmap redimensionné (pour les vignettes).
     */
    fun loadThumbnail(context: Context, assetPath: String, reqWidth: Int = 300): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, options) }

            options.inSampleSize = calculateInSampleSize(options, reqWidth)
            options.inJustDecodeBounds = false

            context.assets.open(assetPath).use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }
        } catch (_: IOException) {
            null
        }
    }

    /**
     * Transforme un nom de fichier en nom lisible.
     * Ex: "intercessors_squad.png" -> "Intercessors Squad"
     */
    fun fileNameToDisplayName(fileName: String): String {
        return fileName
            .substringBeforeLast(".")
            .replace("_", " ")
            .replace("-", " ")
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar { it.uppercaseChar() }
            }
    }

    private fun isImageFile(fileName: String): Boolean {
        val ext = fileName.substringAfterLast(".", "").lowercase()
        return ext in IMAGE_EXTENSIONS
    }

    private fun hasImages(context: Context, path: String): Boolean {
        return try {
            val files = context.assets.list(path) ?: emptyArray()
            files.any { isImageFile(it) }
        } catch (_: IOException) {
            false
        }
    }

    private fun hasSubDirs(context: Context, path: String): Boolean {
        return try {
            val entries = context.assets.list(path) ?: emptyArray()
            entries.any { hasImages(context, "$path/$it") }
        } catch (_: IOException) {
            false
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int): Int {
        val width = options.outWidth
        var inSampleSize = 1
        if (width > reqWidth) {
            val halfWidth = width / 2
            while (halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
