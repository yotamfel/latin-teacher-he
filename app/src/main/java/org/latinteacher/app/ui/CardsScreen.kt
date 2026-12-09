package org.latinteacher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.latinteacher.app.R
import org.latinteacher.app.model.Block
import org.latinteacher.app.model.Card
import org.latinteacher.app.model.Content
import org.latinteacher.app.model.CourseUnit

/** The grammar cards of a unit, one at a time. */
@Composable
fun CardsScreen(content: Content, unit: CourseUnit, onDone: () -> Unit, onClose: () -> Unit) {
    val cards = content.cards[unit.n] ?: emptyList()
    var index by rememberOnScreen("card", unit.n) { mutableIntStateOf(0) }   // the card in hand is kept when the phone is turned
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text(stringResource(R.string.close)) }
            Text(unitTitle(unit), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
            Text(stringResource(R.string.card_of, index + 1, cards.size), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val card = cards.getOrNull(index)
        if (card != null) {
            key(index) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
                    CardBody(content, card)
                    if (index == cards.size - 1) {
                        Text(stringResource(R.string.grammar_reference, unit.refs), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 16.dp))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (index > 0) {
                OutlinedButton(onClick = { index-- }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.previous)) }
            }
            Button(
                onClick = { if (index < cards.size - 1) index++ else onDone() },
                modifier = Modifier.weight(1f).testTag("card-next"),
            ) {
                Text(stringResource(if (index < cards.size - 1) R.string.next else R.string.done))
            }
        }
    }
}

@Composable
fun CardBody(content: Content, card: Card) {
    val language = LocalLearningLanguage.current
    val translations = LocalHebrewContent.current
    val hebrew = translations.card(content.units[card.unit].id, card.title)
    val hebrewOnly = hebrew?.takeIf { language == LearningLanguage.HEBREW }
    val titleStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
    val titleModifier = Modifier.padding(bottom = 8.dp).heading().testTag("card-title")
    if (hebrewOnly != null) {
        HebrewText(hebrewOnly.substringBefore('\n'), titleModifier, titleStyle)
        HebrewText(hebrewOnly.substringAfter('\n', ""), style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp))
    } else {
        Text(card.title, style = titleStyle, modifier = titleModifier)
    }
    for (block in card.blocks) {
        when (block) {
            is Block.Para -> if (hebrewOnly == null) Text(markup(block.text), style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp,
                modifier = Modifier.padding(vertical = 6.dp))
            is Block.Item -> if (hebrewOnly == null) Text(markup(block.text), style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp,
                modifier = Modifier.padding(start = 12.dp, top = 2.dp, bottom = 2.dp))
            is Block.Table -> content.paradigms[block.id]?.let { ParadigmTable(it, Modifier.padding(vertical = 8.dp)) }
            is Block.Example -> Column(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(12.dp)
            ) {
                Text(latin(block.latin), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer)
                StudyText(
                    block.english, block.sentenceId?.let { translations.translations(it).firstOrNull() },
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(block.citation, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
                if (block.note.isNotEmpty()) {
                    Column(Modifier.padding(top = 6.dp)) {
                        StudyText(block.note, translations.note(block.note), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer, englishMarkup = true)
                    }
                }
            }
        }
    }
    if (language == LearningLanguage.BILINGUAL && hebrew != null) {
        HebrewText(hebrew.substringBefore('\n'), Modifier.padding(top = 16.dp).heading(), titleStyle)
        HebrewText(hebrew.substringAfter('\n', ""), style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp))
    }
}
