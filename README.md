# AnimeWorld (Seekho Assignment)

Objective: A simple Android app using the Jikan API to fetch and display a list of anime series, with details and trailers. Built with MVVM, Retrofit, Room, and Jetpack Compose.

Features
- Top Anime list from Jikan (title, episodes, rating, poster)
- Anime detail page with:
  - Trailer player (WebView) when available
  - Fallback to poster image when no trailer
  - Title, Synopsis, Genres, Main Cast, Episodes, Rating
- Offline cache with Room; list and details are available offline once fetched
- Manual refresh for list and details
- Error handling for API and DB operations
- UI toggle to hide/show images (design constraint: turn off profile images without breaking layout)
- Settings screen:
  - Toggle images on/off (persisted)
  - Theme selection: System, Dynamic, Sakura, Midnight, Neon (persisted)
- Material 3 UI polish:
  - LargeTopAppBar with collapsing behavior
  - Search and Sort (Rank, Score, Title)
  - Chips for Genres and Cast
  - Image placeholders (Coil Subcompose)
- Android 12+ Splash Screen (pre-12 fallback included)

Architecture
- MVVM with a simple Service Locator for DI
- Repository mediates between Retrofit (remote) and Room (local)
- StateFlow + UiState for reactive UI
- Jetpack Compose for UI, Navigation-Compose for routing

Tech stack
- Kotlin, Coroutines, Flow
- Retrofit + Moshi + OkHttp
- Room (KSP)
- Jetpack Compose Material 3
- Coil for image loading
- Navigation-Compose
- DataStore Preferences (persist UI settings)
- Android 12+ Splash Screen API

Getting started
1) Requirements
- Android Studio Ladybug or newer
- JDK 11
- Min SDK 33, Target SDK 36

2) Build & Run
- Sync Gradle from Android Studio, then run the app on a device/emulator.
- Or from terminal (Windows cmd):
```cmd
E:\AndroidStudioProjects\AnimeWorld\gradlew.bat --no-daemon clean assembleDebug
```
The APK will be generated in `app/build/outputs/apk/debug/`.

3) App usage
- Home shows Top Anime. Tap a card to open its details.
- Use the refresh button in the app bar to re-fetch.
- Use the eye icon to hide/show images globally (persists).
- Tap the gear icon to open Settings and choose a theme:
  - System (light/dark by system), Dynamic (Android 12+), Sakura, Midnight, Neon.
- On the detail page:
  - Trailer auto-plays if available; otherwise shows poster (if images enabled).
  - Tap Open Trailer to launch externally.
  - Tap Share to share the MAL link.

Offline behavior
- On first run with network: list and details are cached.
- Without internet:
  - List shows last cached items.
  - Detail shows last cached info for that anime.
- When connection is back, press refresh to sync.

Design constraint (no profile images)
- Toggle the eye icon or disable images in Settings to hide all images without breaking layout.

Assumptions
- Jikan API can rate-limit; errors are shown in UI and cache still renders.
- Trailer is displayed via WebView using `embed_url` when provided.
- Main cast is derived from characters API entries with role "Main" (top ~6 names).

Known limitations / Future work
- No pagination for Top Anime (loads first page only).
- No background automatic sync; manual refresh is provided.
- Basic error UI; could add snackbars and retry strategies.
- No network connectivity observer; could auto-refresh when back online.
- No Hilt; a simple Service Locator is used.
- Favorites not implemented yet; easy to add as a Room flag and a filter.

Project structure
- data/
  - remote/ Retrofit API + models
  - local/ Room entity/DAO/DB + DataStore SettingsRepository
  - Repository.kt
- ui/
  - list/ List screen + VM
  - detail/ Detail screen + VM
  - settings/ Settings screen
  - common/ UiState
  - theme/ Compose theming (Material 3, anime palettes)
- di/ ServiceLocator

API references
- Top Anime: https://api.jikan.moe/v4/top/anime
- Anime Details: https://api.jikan.moe/v4/anime/{anime_id}
- Characters: https://api.jikan.moe/v4/anime/{anime_id}/characters

License
- For assignment/review purposes.
