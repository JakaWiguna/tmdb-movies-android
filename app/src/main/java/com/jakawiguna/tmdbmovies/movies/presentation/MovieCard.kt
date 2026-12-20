package com.jakawiguna.tmdbmovies.movies.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.network.ImageUrls
import com.jakawiguna.tmdbmovies.core.ui.formatRating
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie

private const val TABULAR_FIGURES = "tnum"
private val STAR_SIZE = 16.dp
private val TEXT_GAP = 8.dp
private const val POSTER_RATIO = 2f / 3f
private val PLACEHOLDER_ICON_SIZE = 48.dp

/** One movie in the grid. Poster, title, rating and year merge into a single item for screen readers. */
@Composable
fun MovieCard(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rating = formatRating(movie.voteAverage)
    val year = movie.releaseYear
    val description = movieDescription(movie.title, rating, year)

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Poster(movie.posterPath)
        Spacer(Modifier.height(TEXT_GAP))
        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (rating != null || year != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (rating != null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(STAR_SIZE),
                    )
                    Text(text = rating, style = MaterialTheme.typography.labelMedium)
                }
                if (year != null) {
                    Text(
                        text = year,
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TABULAR_FIGURES),
                    )
                }
            }
        }
    }
}

@Composable
private fun Poster(posterPath: String?) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(POSTER_RATIO)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        val url = ImageUrls.poster(posterPath)
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_movie),
                contentDescription = null,
                modifier = Modifier.size(PLACEHOLDER_ICON_SIZE).align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun movieDescription(
    title: String,
    rating: String?,
    year: String?,
): String =
    listOfNotNull(
        title,
        rating?.let { stringResource(R.string.movie_rating_out_of_ten, it) },
        year,
    ).joinToString(", ")
