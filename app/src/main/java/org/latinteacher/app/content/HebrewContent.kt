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
    private val reading: Map<String, String> = emptyMap(),
    private val passageTitles: Map<String, String> = emptyMap(),
    private val passageIntroductions: Map<String, String> = emptyMap(),
    private val questions: Map<String, Map<String, HebrewQuestion>> = emptyMap(),
    private val tableTitles: Map<String, String> = emptyMap(),
    private val tableLabels: Map<String, String> = emptyMap(),
    private val tableMeanings: Map<String, String> = emptyMap(),
    private val notes: Map<String, String> = emptyMap(),
) {
    fun card(unit: String, title: String): String? = cards[unit]?.get(title)

    fun gloss(lemma: String): String? = words[lemma]?.takeIf { it.isNotBlank() }

    fun translations(id: Int): List<String> = sentences[id.toString()]?.split('|').orEmpty()

    fun unitTitle(id: String): String? = unitTitles[id]

    fun unitSummary(id: String): String? = unitSummaries[id]

    fun readingTranslation(id: Int): String? = reading[id.toString()]

    fun passageTitle(id: String): String? = passageTitles[id]

    fun passageIntro(id: String): String? = passageIntroductions[id]

    fun question(passage: String, englishQuestion: String): HebrewQuestion? = questions[passage]?.get(englishQuestion)
    fun tableTitle(english: String): String? = tableTitles[english]
    fun tableLabel(english: String): String? = tableLabels[english]
    fun tableMeaning(english: String): String? = tableMeanings[english]
    fun note(english: String): String? = notes[english]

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
                reading = readTsv(assets, "reading-he.tsv"),
                passageTitles = readTsv(assets, "passages-he.tsv"),
                passageIntroductions = readTsv(assets, "passage-intros-he.tsv"),
                questions = readQuestions(assets),
                tableTitles = readTsv(assets, "table-titles-he.tsv"),
                tableLabels = readTsv(assets, "table-labels-he.tsv"),
                tableMeanings = readTsv(assets, "table-meanings-he.tsv"),
                notes = readTsv(assets, "notes-he.tsv"),
            )
        }

        private fun readTsv(assets: AssetManager, name: String): Map<String, String> =
            assets.open(name).bufferedReader().useLines { lines ->
                lines.filter { it.isNotBlank() && !it.startsWith("#") }.associate { line ->
                    line.substringBefore('\t') to line.substringAfter('\t', "")
                }
            }

        private fun readQuestions(assets: AssetManager): Map<String, Map<String, HebrewQuestion>> =
            assets.open("questions-he.json").bufferedReader().use { reader ->
                (Json.parse(reader.readText()) as Map<*, *>).entries.associate { (passage, entries) ->
                    passage as String to (entries as Map<*, *>).entries.associate { (question, fields) ->
                        val row = fields as Map<*, *>
                        val options = (row["options"] as Map<*, *>).entries.associate { (source, text) ->
                            source as String to text as String
                        }
                        question as String to HebrewQuestion(row["prompt"] as String, options, row["explanation"] as String)
                    }
                }
            }
    }
}

data class HebrewQuestion(val prompt: String, val options: Map<String, String>, val explanation: String)
