package org.chyavorec.app.ui.screens.catalog

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.ContentHeading
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.ui.graphics.graphicsLayer
import org.chyavorec.app.util.DataLabels
import org.chyavorec.app.ui.components.rememberReducedMotion
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.InfoRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import org.chyavorec.app.util.udcSectionName
import org.chyavorec.domain.model.CatalogBook
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically

/**
 * „Библиографски данни“: свити — до три най-полезни реда ([bookSummaryFields]) и другите автори;
 * „Всички“ разгъва цялата таблица (и годината, сигнатурата, раздела и езика от лентата отгоре —
 * записът е цял на едно място). Разгънатото се помни при завъртане; при намалено движение — без анимация.
 */
@Composable
internal fun BookDetailsTable(b: CatalogBook, labels: DataLabels, navigate: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable(b.inv) { mutableStateOf(false) }
    val reduced = rememberReducedMotion()
    val summary = remember(b) { bookSummaryFields(b) }
    // При едър шрифт (от 1.5×) „Всички“ е под заглавката — до нея „Библиографски“ би се късало насред думата.
    val stacked = LocalDensity.current.fontScale >= 1.5f
    val toggle: @Composable () -> Unit = {
        val what = stringResource(if (expanded) R.string.book_details_less_cd else R.string.book_details_all_cd)
        TextButton(onClick = { expanded = !expanded }) {
            Text(
                stringResource(if (expanded) R.string.book_details_less else R.string.action_all),
                Modifier.clearAndSetSemantics { contentDescription = what },
            )
            Spacer(Modifier.width(4.dp))
            val turn by androidx.compose.animation.core.animateFloatAsState(
                if (expanded) 180f else 0f,
                if (reduced) androidx.compose.animation.core.snap() else org.chyavorec.app.ui.theme.AppMotion.defaultSpatial(),
                label = "details-chevron",
            )
            Icon(Icons.Outlined.ExpandMore, null, Modifier.size(18.dp).graphicsLayer { rotationZ = turn })
        }
    }
    Column(modifier) {
        val title: @Composable (Modifier) -> Unit = { m ->
            ContentHeading(stringResource(R.string.book_details), m.padding(vertical = 8.dp))
        }
        if (stacked) {
            title(Modifier)
            toggle()
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                title(Modifier.weight(1f))
                toggle()
            }
        }
        val authors = b.authors
        if (authors.size > 1) OtherAuthorsRow(authors.drop(1)) { CatalogSearchRequests.byAuthor(it, navigate) }
        BookField.entries.filter { it.present(b) }.forEach { f ->
            if (f in summary) {
                BookFieldRow(b, f, labels)
            } else {
                AnimatedVisibility(
                    expanded,
                    enter = if (reduced) EnterTransition.None else expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                    exit = if (reduced) ExitTransition.None else shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
                ) { BookFieldRow(b, f, labels) }
            }
        }
    }
}

/** Един ред от таблицата; дълго натискане копира сигнатурата / инвентарния номер (за имейл, бележка, гишето). */
@Composable
private fun BookFieldRow(b: CatalogBook, field: BookField, labels: DataLabels) {
    when (field) {
        BookField.PUBLISHER -> InfoRow(stringResource(R.string.book_publisher), listOf(b.publisher, b.city).filter { it.isNotBlank() }.joinToString(", "))
        BookField.YEAR -> InfoRow(stringResource(R.string.book_year), b.year)
        BookField.ISBN -> InfoRow(stringResource(R.string.book_isbn), b.isbn)
        BookField.LANGUAGE -> InfoRow(stringResource(R.string.book_language), labels.language(b.language))
        BookField.DOC_TYPE -> InfoRow(stringResource(R.string.book_doc_type), labels.docType(b.docType))
        BookField.GENRE -> InfoRow(stringResource(R.string.book_genre), b.udcSection?.let { stringResource(R.string.book_genre_udc, udcSectionName(it), b.udc) })
        BookField.KEYWORDS -> InfoRow(stringResource(R.string.book_keywords), b.keywords)
        BookField.CALL_NUMBER -> InfoRow(stringResource(R.string.book_call_number), b.callNumber, copyable = true)
        BookField.INVENTORY -> InfoRow(stringResource(R.string.book_inventory), b.inv.toString(), copyable = true)
        BookField.DEPARTMENT -> InfoRow(stringResource(R.string.book_department), labels.department(b.department))
        BookField.LIBRARY -> InfoRow(stringResource(R.string.book_library), stringResource(R.string.org_library_name))
    }
}

/**
 * Името на автора като връзка: търсене в каталога с филтър „Автор“. Поне 48 dp висока
 * зона за докосване; цветът (златото на връзките, както навсякъде) и иконата с лупа показват, че е действие.
 */
@Composable
internal fun AuthorLink(author: String, style: TextStyle, onClick: (String) -> Unit) {
    val label = stringResource(R.string.book_search_author)
    Row(
        Modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClickLabel = label, role = Role.Button) { onClick(author) }
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(author, style = style, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(6.dp))
        Icon(FolkIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
    }
}

/** „Други автори“ — всеки е връзка към книгите си в каталога (като [AuthorLink]). */
@Composable
private fun OtherAuthorsRow(authors: List<String>, onClick: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.book_other_authors), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.42f).padding(top = 4.dp),
        )
        Column(Modifier.weight(0.58f)) {
            authors.forEach { AuthorLink(it, style = MaterialTheme.typography.bodyMedium, onClick = onClick) }
        }
    }
}
