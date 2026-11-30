# TaleWeaver Copilot Instructions

## Build, test, and lint

Run commands from the repository root with the Gradle wrapper (`gradle/wrapper/gradle-wrapper.properties` specifies Gradle 8.13):

```bash
./gradlew build
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew lint
./gradlew test
./gradlew :app:testDebugUnitTest
./gradlew :app:testDebugUnitTest --tests "com.taleweaver.app.login.presentation.LoginViewModelTest"
./gradlew :app:testDebugUnitTest --tests "*RegistrationViewModelTest"
./gradlew connectedAndroidTest
```

Release assembly requires release signing configuration and a keystore. Firebase requires `app/google-services.json`. `local.properties` contains local Maps/Algolia API keys and signing credentials; do not commit secrets or keystores.

Unit tests use JUnit 4, Mockito Kotlin, Turbine, and Truth. ViewModel tests use `StandardTestDispatcher` and set/reset `Dispatchers.Main`.

## Architecture

The app is a single Android application module (`app`) using Kotlin, Jetpack Compose, Firebase, Room, and Hilt. Features use MVVM with feature-based presentation/domain/data layers: Composables and ViewModels in presentation, repository interfaces and use cases in domain, and repository implementations/data sources in data.

Navigation has two NavHosts: `core/navigation/AppNavigation.kt` owns splash/auth/home flow; `home/presentation/HomeScreen.kt` owns bottom tabs and marketplace destinations. Route constants are in `core/navigation/AppDestination.kt`, tab definitions in `core/navigation/HomeTabs.kt`, and auth graph wiring in `core/navigation/NavigationGraphBuilderExtension.kt`.

Shared services and most repository bindings are provided by Hilt modules under `di/`; `di/RepositoryModuleBinder.kt` binds most feature repositories. Order and rating use feature-local DI modules. `TaleWeaverDatabase` is the Room database for cart and genre data. WorkManager workers are configured in `MyApp`.

## Repository-specific conventions

- ViewModels are `@HiltViewModel` classes with constructor injection. Expose screen state through `StateFlow`; use sealed feature events and `onEvent(...)` when following the established event pattern.
- Use `NavigationEvent` for one-off navigation and `UiEvent` for UI effects such as snackbars. Collect these flows from Composables using `LaunchedEffect`.
- Repositories/use cases represent operation state with `ApiResult<T>` (`Loading`, `Success`, `Error`).
- `Listing` is the central marketplace model. Its GeoFirestore location field must remain named `l` (`GeoPoint?`). `distanceKm` is client-computed and excluded from Firestore. Status values are `AVAILABLE`, `SOLD`, and `RESERVED`.
- Search uses Algolia with location/radius, text, genre facets, and pagination. `SearchViewModel` debounces text input by 300 ms and cancels superseded requests. Expand selected genres with `GenreMatchHelper` before filtering feed/search results.
- Book listing creation combines ISBN scanning (CameraX/ML Kit), Google Books lookup, cached book data, image upload, and listing creation; keep external/data work out of Composables.
- Cart state is Room-backed and controls whether the Cart tab appears in the bottom navigation.
