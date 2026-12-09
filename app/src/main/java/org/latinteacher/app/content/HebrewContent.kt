package org.latinteacher.app.content

import android.content.res.AssetManager

/** Translations are keyed by unit ID and upstream card title, or by dictionary lemma. */
class HebrewContent(
    private val cards: Map<String, Map<String, String>> = emptyMap(),
    private val words: Map<String, String> = emptyMap(),
    private val sentences: Map<String, String> = emptyMap(),
    private val unitTitles: Map<String, String> = emptyMap(),
    private val explanations: Map<String, String> = emptyMap(),
    private val unitSummaries: Map<String, String> = emptyMap(),
) {
    fun card(unit: String, title: String): String? = cards[unit]?.get(title)

    fun gloss(lemma: String): String? = words[lemma]?.takeIf { it.isNotBlank() }

    fun translations(id: Int): List<String> = sentences[id.toString()]?.split('|').orEmpty()

    fun unitTitle(id: String): String? = unitTitles[id]

    fun unitSummary(id: String): String? = unitSummaries[id]

    fun explanationLabel(key: String): String? = explanations[key]?.substringBefore('|')?.takeIf { it.isNotBlank() }

    fun explanationText(key: String): String? = explanations[key]?.substringAfter('|')?.takeIf { it.isNotBlank() }

    companion object {
        fun load(assets: AssetManager): HebrewContent {
            val cards = assets.open("grammar-he.json").bufferedReader().use { reader ->
                (Json.parse(reader.readText()) as Map<*, *>).entries.associate { (unit, entries) ->
                    unit as String to (entries as Map<*, *>).entries.associate { (title, text) ->
                        title as String to text as String
                    }
                }
            }
            return HebrewContent(
                cards = cards,
                words = readTsv(assets, "glossary-he.tsv"),
                sentences = readTsv(assets, "sentences-he.tsv"),
                unitTitles = readTsv(assets, "units-he.tsv"),
                explanations = readTsv(assets, "explain-he.tsv"),
                unitSummaries = readTsv(assets, "units-summary-he.tsv"),
            )
        }

        private fun readTsv(assets: AssetManager, name: String): Map<String, String> =
            assets.open(name).bufferedReader().useLines { lines ->
                lines.filter { it.isNotBlank() && !it.startsWith("#") }.associate { line ->
                    line.substringBefore('\t') to line.substringAfter('\t', "")
                }
            }
    }
}
