package com.jakawiguna.tmdbmovies.navigation

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import androidx.paging.compose.collectAsLazyPagingItems
import com.jakawiguna.tmdbmovies.detail.presentation.DetailRoute
import com.jakawiguna.tmdbmovies.detail.presentation.DetailViewModel
import com.jakawiguna.tmdbmovies.genres.presentation.GenresScreen
import com.jakawiguna.tmdbmovies.genres.presentation.GenresViewModel
import com.jakawiguna.tmdbmovies.movies.presentation.MoviesScreen
import com.jakawiguna.tmdbmovies.movies.presentation.MoviesViewModel
import com.jakawiguna.tmdbmovies.reviews.presentation.ReviewsScreen
import com.jakawiguna.tmdbmovies.reviews.presentation.ReviewsViewModel

private const val TRANSITION_MILLIS = 250
private const val SLIDE_FRACTION_DIVISOR = 10

// Material 3 emphasized easing, split into its decelerate (enter) and accelerate (exit) curves.
private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

/** The app's navigation: Genres, then Movies, then Detail, then Reviews. */
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(GenresKey)
    val context = LocalContext.current

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        transitionSpec = { forwardTransition(context) },
        popTransitionSpec = { backTransition(context) },
        predictivePopTransitionSpec = { backTransition(context) },
        entryProvider =
            entryProvider {
                entry<GenresKey> { GenresEntry(backStack) }
                entry<MoviesKey> { key -> MoviesEntry(key, backStack) }
                entry<DetailKey> { key -> DetailEntry(key, backStack) }
                entry<ReviewsKey> { key -> ReviewsEntry(key, backStack) }
            },
    )
}

@Composable
private fun GenresEntry(backStack: NavBackStack<NavKey>) {
    val viewModel = hiltViewModel<GenresViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    GenresScreen(
        state = state,
        onGenreClick = { genre -> backStack.navigate(from = GenresKey, to = MoviesKey(genre.id, genre.name)) },
        onRetry = viewModel::retry,
    )
}

@Composable
private fun MoviesEntry(
    key: MoviesKey,
    backStack: NavBackStack<NavKey>,
) {
    val viewModel =
        hiltViewModel<MoviesViewModel, MoviesViewModel.Factory>(
            creationCallback = { factory -> factory.create(key.genreId) },
        )
    MoviesScreen(
        genreName = key.genreName,
        movies = viewModel.movies.collectAsLazyPagingItems(),
        onMovieClick = { movie -> backStack.navigate(from = key, to = DetailKey(movie.id)) },
        onBack = { backStack.removeLastOrNull() },
    )
}

@Composable
private fun DetailEntry(
    key: DetailKey,
    backStack: NavBackStack<NavKey>,
) {
    val viewModel =
        hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(key.movieId) },
        )
    DetailRoute(
        viewModel = viewModel,
        onBack = { backStack.removeLastOrNull() },
        onReviewsClick = { title -> backStack.navigate(from = key, to = ReviewsKey(key.movieId, title)) },
    )
}

@Composable
private fun ReviewsEntry(
    key: ReviewsKey,
    backStack: NavBackStack<NavKey>,
) {
    val viewModel =
        hiltViewModel<ReviewsViewModel, ReviewsViewModel.Factory>(
            creationCallback = { factory -> factory.create(key.movieId) },
        )
    ReviewsScreen(
        movieTitle = key.movieTitle,
        reviews = viewModel.reviews.collectAsLazyPagingItems(),
        onBack = { backStack.removeLastOrNull() },
    )
}

/** Adds [to] only while [from] is still on top, so a double tap cannot push the same screen twice. */
private fun NavBackStack<NavKey>.navigate(
    from: NavKey,
    to: NavKey,
) {
    if (lastOrNull() == from) add(to)
}

private fun AnimatedContentTransitionScope<Scene<NavKey>>.forwardTransition(context: Context): ContentTransform {
    if (!context.animationsEnabled()) return EnterTransition.None togetherWith ExitTransition.None
    return (
        fadeIn(tween(TRANSITION_MILLIS, easing = EmphasizedDecelerate)) +
            slideInHorizontally(tween(TRANSITION_MILLIS, easing = EmphasizedDecelerate)) { it / SLIDE_FRACTION_DIVISOR }
    ) togetherWith (
        fadeOut(tween(TRANSITION_MILLIS, easing = EmphasizedAccelerate)) +
            slideOutHorizontally(
                tween(TRANSITION_MILLIS, easing = EmphasizedAccelerate),
            ) { -it / SLIDE_FRACTION_DIVISOR }
    )
}

private fun AnimatedContentTransitionScope<Scene<NavKey>>.backTransition(context: Context): ContentTransform {
    if (!context.animationsEnabled()) return EnterTransition.None togetherWith ExitTransition.None
    return (
        fadeIn(tween(TRANSITION_MILLIS, easing = EmphasizedDecelerate)) +
            slideInHorizontally(
                tween(TRANSITION_MILLIS, easing = EmphasizedDecelerate),
            ) { -it / SLIDE_FRACTION_DIVISOR }
    ) togetherWith (
        fadeOut(tween(TRANSITION_MILLIS, easing = EmphasizedAccelerate)) +
            slideOutHorizontally(
                tween(TRANSITION_MILLIS, easing = EmphasizedAccelerate),
            ) { it / SLIDE_FRACTION_DIVISOR }
    )
}

/** False when the user turned animations off (animation scale 0), so navigation switches instantly. */
private fun Context.animationsEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
