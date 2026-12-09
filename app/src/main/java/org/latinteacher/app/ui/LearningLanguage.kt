package org.latinteacher.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import org.latinteacher.app.R
import org.latinteacher.app.content.HebrewContent
import org.latinteacher.app.model.CourseUnit
import org.latinteacher.app.model.Explanation

enum class LearningLanguage(val key: String, val label: Int, val locale: String) {
    ENGLISH("en", R.string.language_english, "en"),
    HEBREW("he", R.string.language_hebrew, "he"),
    BILINGUAL("both", R.string.language_bilingual, "he");

    companion object {
        fun fromKey(key: String): LearningLanguage = entries.firstOrNull { it.key == key } ?: ENGLISH
    }
}

internal val LocalLearningLanguage = staticCompositionLocalOf { LearningLanguage.ENGLISH }
internal val LocalHebrewContent = staticCompositionLocalOf { HebrewContent() }

@Composable
internal fun HebrewText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    Text(markup(text), modifier.fillMaxWidth(), style = style.copy(textDirection = TextDirection.Rtl),
        textAlign = TextAlign.Right, color = color)
}

@Composable
internal fun WordGloss(lemma: String, english: String, style: TextStyle, color: Color) {
    StudyText(english, LocalHebrewContent.current.gloss(lemma), style = style, color = color)
}

@Composable
internal fun glossFor(lemma: String, english: String): String {
    val hebrew = LocalHebrewContent.current.gloss(lemma) ?: return english
    return when (LocalLearningLanguage.current) {
        LearningLanguage.ENGLISH -> english
        LearningLanguage.HEBREW -> "\u2067$hebrew\u2069"
        LearningLanguage.BILINGUAL -> "$english · \u2067$hebrew\u2069"
    }
}

@Composable
internal fun StudyText(
    english: String,
    hebrew: String?,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    englishMarkup: Boolean = false,
) {
    val mode = LocalLearningLanguage.current
    if (mode != LearningLanguage.HEBREW || hebrew == null) {
        Text(if (englishMarkup) markup(english) else AnnotatedString(english),
            modifier = modifier, style = style, color = color)
    }
    if (mode != LearningLanguage.ENGLISH && hebrew != null) {
        HebrewText(hebrew, if (mode == LearningLanguage.HEBREW) modifier else Modifier, style, color)
    }
}

@Composable
internal fun unitTitle(unit: CourseUnit): String {
    return learningText(unit.title, LocalHebrewContent.current.unitTitle(unit.id))
}

@Composable
internal fun explanationLabel(explanation: Explanation?, fallback: String): String =
    learningText(explanation?.label ?: fallback, explanation?.let { LocalHebrewContent.current.explanationLabel(it.key) })

@Composable
internal fun explanationText(explanation: Explanation): String =
    learningText(explanation.text, LocalHebrewContent.current.explanationText(explanation.key))

@Composable
internal fun learningText(english: String, hebrew: String?): String {
    if (hebrew == null) return english
    return when (LocalLearningLanguage.current) {
        LearningLanguage.ENGLISH -> english
        LearningLanguage.HEBREW -> hebrew
        LearningLanguage.BILINGUAL -> english + "\n" + hebrew
    }
}
