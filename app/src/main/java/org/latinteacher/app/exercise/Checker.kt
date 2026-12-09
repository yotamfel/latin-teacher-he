package org.latinteacher.app.exercise

import org.latinteacher.app.model.Sentence

/** Decides whether an answer is right. */
object Checker {

    /**
     * Lower case, no punctuation, single spaces: so tiles compare with a written translation.
     * An apostrophe inside a word stays (don't); one at the edge of a word is a quotation mark and goes.
     */
    fun normalise(s: String): String =
        s.lowercase().replace(Regex("[^\\p{L}\\p{N}' -]"), " ")
            .replace(Regex("(?<![\\p{L}\\p{N}])'|'(?![\\p{L}\\p{N}])"), " ")
            .trim().replace(Regex("\\s+"), " ")

    fun tiles(ex: TilesExercise, chosen: List<String>): Boolean {
        val written = chosen.joinToString(" ")
        return ex.hebrewAnswer?.let { hebrewTranslation(listOf(it), written) } ?: translation(ex.sentence, written)
    }

    /** Whether a translation is, word for word, one the course has. Anything else the learner judges. */
    fun translation(sentence: Sentence, written: String): Boolean {
        val given = normalise(written)
        return given.isNotEmpty() &&
            (given == normalise(sentence.translation) || sentence.alternatives.any { normalise(it) == given })
    }

    /** Ignore Hebrew vocalization and punctuation while leaving word boundaries and letters intact. */
    fun hebrewTranslation(accepted: List<String>, written: String): Boolean {
        fun normalizeHebrew(text: String) = normalise(text.replace(Regex("[\\u0591-\\u05BD\\u05BF\\u05C1\\u05C2\\u05C4\\u05C5\\u05C7]"), ""))
        val given = normalizeHebrew(written)
        return given.isNotEmpty() && accepted.any { normalizeHebrew(it) == given }
    }

    /**
     * Latin word order is free, so a built sentence is right when it uses exactly the author's words,
     * in whatever order.
     */
    fun build(ex: BuildExercise, chosen: List<String>): Boolean =
        chosen.map { it.lowercase() }.sorted() == ex.words.map { it.lowercase() }.sorted()

    fun find(ex: FindExercise, tapped: Int?): Boolean = tapped != null && tapped in ex.answers

    /** Cells are compared by spelling, so either of two identical forms fits either place. */
    fun table(ex: TableExercise, filled: List<String?>): Boolean =
        ex.blanks.indices.all { filled.getOrNull(it) == ex.answer(ex.blanks[it]) }

    fun pair(ex: PairsExercise, latin: String, english: String): Boolean = ex.pairs[latin] == english

    /** A scanned line: every syllable that counts is marked 'L' or 'S' as the line has it. */
    fun scan(ex: ScanExercise, marks: List<Char?>): Boolean =
        ex.verse.syllables.withIndex().all { (i, s) -> !s.counted || marks.getOrNull(i) == (if (s.long) 'L' else 'S') }

    fun syllable(ex: SyllableExercise, picked: String?): Boolean = picked != null && picked in ex.answers
}
