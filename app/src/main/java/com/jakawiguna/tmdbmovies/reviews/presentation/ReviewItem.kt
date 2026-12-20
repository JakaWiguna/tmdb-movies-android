package com.jakawiguna.tmdbmovies.reviews.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.ui.formatRating
import com.jakawiguna.tmdbmovies.core.ui.readingWidth
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private const val COLLAPSED_LINES = 4
private val BLANK_LINE_RUN = Regex("\n{3,}")
private val ITEM_PADDING = 16.dp
private val STAR_SIZE = 16.dp
private val AUTHOR_GAP = 4.dp
private val ITEM_VERTICAL_PADDING = 16.dp

/** TMDB reviews are markdown; emphasis markers would show as stray asterisks, so they are dropped. */
internal fun plainReviewText(content: String): String =
    content
        .replace("\r\n", "\n")
        .replace("*", "")
        .replace(BLANK_LINE_RUN, "\n\n")
        .trim()

/** The review date in the user's locale, or null when TMDB sent none or it cannot be read. */
internal fun formatReviewDate(
    createdAt: String?,
    locale: Locale = Locale.getDefault(),
): String? =
    createdAt?.let {
        runCatching {
            DateTimeFormatter
                .ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(locale)
                .withZone(ZoneOffset.UTC)
                .format(Instant.parse(it))
        }.getOrNull()
    }

/** One review. Long text collapses to [COLLAPSED_LINES]; expansion state lives with the item. */
@Composable
fun ReviewItem(
    review: Review,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable(review.id) { mutableStateOf(false) }
    var canExpand by rememberSaveable(review.id) { mutableStateOf(false) }

    Column(modifier = modifier.readingWidth().padding(horizontal = ITEM_PADDING, vertical = ITEM_VERTICAL_PADDING)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = review.author, style = MaterialTheme.typography.titleSmall)
                formatReviewDate(review.createdAt)?.let { date ->
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            formatRating(review.rating ?: 0.0)?.let { rating ->
                val description = stringResource(R.string.movie_rating_out_of_ten, rating)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        modifier = Modifier.size(STAR_SIZE),
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = rating,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.semantics { contentDescription = description },
                    )
                }
            }
        }
        Spacer(Modifier.height(AUTHOR_GAP))
        Text(
            text = plainReviewText(review.content),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_LINES,
            onTextLayout = { result -> if (!expanded) canExpand = result.hasVisualOverflow },
        )
        if (canExpand) {
            TextButton(
                onClick = { expanded = !expanded },
                contentPadding = PaddingValues(horizontal = 0.dp),
            ) {
                Text(stringResource(if (expanded) R.string.reviews_show_less else R.string.reviews_read_more))
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = AUTHOR_GAP))
    }
}
