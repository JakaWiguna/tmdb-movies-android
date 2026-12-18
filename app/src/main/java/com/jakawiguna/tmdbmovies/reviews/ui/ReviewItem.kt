package com.jakawiguna.tmdbmovies.reviews.ui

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
import com.jakawiguna.tmdbmovies.reviews.domain.Review

private const val COLLAPSED_LINES = 4
private val ITEM_PADDING = 16.dp
private val STAR_SIZE = 16.dp
private val AUTHOR_GAP = 4.dp
private val ITEM_VERTICAL_PADDING = 16.dp

/** TMDB reviews are markdown; emphasis markers would show as stray asterisks, so they are dropped. */
internal fun plainReviewText(content: String): String = content.replace("*", "")

/** One review. Long text collapses to [COLLAPSED_LINES]; expansion state lives with the item. */
@Composable
fun ReviewItem(
    review: Review,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable(review.id) { mutableStateOf(false) }
    var canExpand by rememberSaveable(review.id) { mutableStateOf(false) }

    Column(modifier = modifier.padding(horizontal = ITEM_PADDING, vertical = ITEM_VERTICAL_PADDING)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = review.author,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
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
            style = MaterialTheme.typography.bodyMedium,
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
