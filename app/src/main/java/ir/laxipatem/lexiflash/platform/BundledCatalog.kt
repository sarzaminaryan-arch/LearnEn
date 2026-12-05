package ir.laxipatem.lexiflash.platform

import android.content.Context
import ir.laxipatem.lexiflash.data.model.DeckJsonCodec
import ir.laxipatem.lexiflash.data.model.JsonParser
import ir.laxipatem.lexiflash.data.model.JsonValue
import java.io.IOException
import java.util.Locale

/**
 * Read-only catalogue shipped in the APK so curated decks remain available
 * without a network connection. Remote catalogue entries can be added alongside
 * these, but bundled deck identifiers are resolved only against this manifest.
 */
class BundledCatalog(context: Context) {
    private val assets = context.applicationContext.assets
    private val entriesById: Map<String, CatalogEntry> by lazy { readEntries() }
    private val preparedTranslations: Map<String, String> by lazy { readPreparedTranslations() }

    fun entries(): List<CatalogEntry> = entriesById.values.toList()

    /** Finds an exact, pre-written Persian sentence translation, ignoring punctuation and case. */
    fun translationFor(english: String): String? = preparedTranslations[normaliseSentence(english)]

    /** Reads a bundled deck by catalogue id; an arbitrary path is never opened. */
    fun deck(id: String): Result<String> = runCatching {
        if (id !in entriesById) throw IOException("This bundled deck is not in the catalogue.")
        assets.open("catalog/decks/$id.json").bufferedReader(Charsets.UTF_8).use { reader ->
            val body = reader.readText()
            if (body.isBlank()) throw IOException("The bundled deck file is empty.")
            body
        }
    }

    private fun readEntries(): Map<String, CatalogEntry> = try {
        val manifest = assets.open(MANIFEST).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JsonParser.parseOrNull(manifest) as? JsonValue.Obj
            ?: throw IOException("The bundled catalogue is not valid JSON.")
        val decks = root.array("decks") ?: throw IOException("The bundled catalogue has no decks.")
        decks.mapNotNull { raw ->
            val obj = raw as? JsonValue.Obj ?: return@mapNotNull null
            val id = obj.string("id")?.trim()?.takeIf { ID.matches(it) } ?: return@mapNotNull null
            val title = obj.string("title")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            CatalogEntry(
                id = id,
                title = title,
                description = obj.string("description")?.trim().orEmpty(),
                url = "asset://$id",
                cardCount = obj.int("card_count")?.coerceAtLeast(0) ?: 0
            )
        }.distinctBy { it.id }.associateBy { it.id }
    } catch (error: Exception) {
        throw IllegalStateException("The bundled catalogue could not be loaded.", error)
    }

    private fun readPreparedTranslations(): Map<String, String> = buildMap {
        entriesById.keys.forEach { id ->
            runCatching {
                assets.open("catalog/decks/$id.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrNull()?.let { json ->
                DeckJsonCodec.parseResult(json).getOrNull()?.allCards()?.forEach { card ->
                    val persian = card.persian
                    if (!persian.isNullOrBlank()) {
                        val key = normaliseSentence(card.english)
                        if (key !in this) put(key, persian)
                    }
                }
            }
        }
    }

    private fun normaliseSentence(text: String): String = text
        .lowercase(Locale.ROOT)
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")

    private companion object {
        const val MANIFEST = "catalog/catalog.json"
        val ID = Regex("[a-z0-9]+(?:-[a-z0-9]+)*")
    }
}
