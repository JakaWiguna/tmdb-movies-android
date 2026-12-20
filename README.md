# TMDB Movies

Android app to browse movies by genre, using the [TMDB API](https://www.themoviedb.org/documentation/api).

Built with Kotlin, Jetpack Compose and Material 3.

## Features

- Genre list
- Movies by genre, with endless scrolling
- Movie detail
- Reviews, with endless scrolling
- Trailer on YouTube (opens in the YouTube app or browser if the player fails)
- Loading, empty and error states, with retry

## Setup

1. Get a Read Access Token from https://www.themoviedb.org/settings/api.
2. Copy `.env.example` to `.env` and set `TMDB_TOKEN`.
3. Open the project in Android Studio (JDK 21) and run `app`.

`.env` is gitignored. Without a token the app builds but API calls return 401.

## Test

```
./gradlew spotlessCheck detekt :app:lintDebug :app:testDebugUnitTest :app:assembleDebug
```

CI runs the same command.

## Structure

Code is grouped by feature. Each feature has `data`, `domain`, `presentation` and `di`.

```
app/src/main/java/com/jakawiguna/tmdbmovies/
├── MainActivity.kt, TmdbApp.kt
├── core/
│   ├── error/            AppError, AppResult, SafeApiCall
│   ├── network/          TmdbApi, NetworkModule, interceptors, PagedDto
│   └── ui/               StateViews, ListState, PagedListContent, theme/
├── navigation/           Keys, AppNavigation
├── genres/
│   ├── data/             remote/, mapper/, repository/
│   ├── domain/           model/, repository/, usecase/
│   ├── presentation/     GenresScreen, GenresViewModel, AboutSheet
│   └── di/
├── movies/
│   ├── data/             remote/, mapper/, paging/, repository/
│   ├── domain/           model/, repository/, usecase/
│   ├── presentation/     MoviesScreen, MoviesViewModel, MovieCard
│   └── di/
├── detail/
│   ├── data/             remote/, mapper/, repository/
│   ├── domain/           model/, repository/, usecase/, TrailerSelector
│   ├── presentation/     DetailScreen, DetailViewModel, TrailerPlayer
│   └── di/
└── reviews/
    ├── data/             remote/, mapper/, paging/, repository/
    ├── domain/           model/, repository/, usecase/
    ├── presentation/     ReviewsScreen, ReviewsViewModel, ReviewItem
    └── di/
```

Tests in `app/src/test/` mirror this layout.

Flow: `Screen → ViewModel → UseCase → Repository → TMDB API`

## Notes

- The token is in the app build, so anyone can read it from the APK. This is fine for an assessment, not for production.
- No database. Responses are cached by OkHttp, and an expired cached copy is used when the network is down.

## Attribution

This product uses the TMDB API but is not endorsed or certified by TMDB.
