# Square Repos — Android Challenge

A clean, production-quality Android app that displays the public repositories of the [Square GitHub organisation](https://github.com/square).

---

## 📸 Features

- **Scrollable list** of Square's public GitHub repos
- **Material 3 design** with collapsing top app bar, cards, chips
- **Loading / Content / Error / Empty states** — every UI state is handled
- **Pull-to-refresh** — swipe down to reload
- **Live search** — filter by name, description, language, or topic (no extra network call)
- **Smart sorting** — active repos by star count ↓, archived repos at the bottom
- **Dark mode** support

---

## 🏗️ Architecture

The project follows **Clean Architecture** with three clearly separated layers, mapped to packages:

```
com.square.repos
├── data/           ← Data layer (Retrofit, DTOs, mapper, repository impl)
├── domain/         ← Domain layer (pure Kotlin: models, repo interface, use case)
└── presentation/   ← Presentation layer (ViewModel, Compose UI, theme)
```

### Layer responsibilities

| Layer | Responsibility |
|---|---|
| **data** | Fetch from GitHub API, map DTOs → domain models |
| **domain** | Business rules (sorting logic), defines contracts the data layer must fulfil |
| **presentation** | MVVM with `StateFlow`, renders UI states |

### Key patterns used

- **MVVM** — `RepositoriesViewModel` holds all state; composables are stateless
- **Unidirectional Data Flow (UDF)** — single `StateFlow<RepositoriesUiState>` as source of truth
- **Repository pattern** — `RepositoryRepository` interface in domain; `RepositoryRepositoryImpl` in data
- **Use case** — `GetOrganisationReposUseCase` encapsulates the one business rule (fetch + sort)
- **Sealed interface** — `RepositoriesUiState` makes every UI state exhaustively handled at compile time

---

## 🔧 Tech Stack

| Component | Library |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Dependency Injection | Hilt |
| Networking | Retrofit 2 + OkHttp 4 |
| JSON | Gson converter |
| Image loading | Coil |
| Async | Kotlin Coroutines + Flow |
| Unit testing | JUnit 4 + MockK + Turbine |
| UI testing | Compose Test + Hilt Test |

---

## 🧪 Testing

### Unit tests (`app/src/test/`)

| Test class | What's tested |
|---|---|
| `GetOrganisationReposUseCaseTest` | Sorting logic, delegation, exception propagation |
| `RepositoriesViewModelTest` | All UiState transitions, search filtering, retry |
| `RepositoryRepositoryImplTest` | DTO → domain mapping, null handling |

Run all unit tests:
```bash
./gradlew test
```

### Instrumented tests (`app/src/androidTest/`)

`RepositoriesScreenTest` verifies that the top app bar and search bar render correctly on a real device/emulator.

Run on a connected device or emulator:
```bash
./gradlew connectedAndroidTest
```

---

## 🚀 Build & Run

**Prerequisites:** Android Studio Hedgehog (2023.1) or newer, JDK 11+

1. Clone / unzip the project
2. Open in Android Studio
3. Let Gradle sync complete
4. Run on emulator or device (API 24+)

No API key or configuration required — the GitHub public API is used anonymously.

> **Note:** Anonymous GitHub API calls are rate-limited to 60 requests/hour per IP. This is plenty for normal usage of this app.

---

## 🤔 Design decisions & trade-offs

### Why Hilt over manual DI / Koin?
Hilt is the recommended DI framework for Android. It integrates well with `@HiltViewModel`, eliminates boilerplate, and its compile-time validation catches misconfiguration early. For a project of this size, Koin would also be fine, but Hilt was specifically mentioned in the hints.

### Why `StateFlow` over `LiveData`?
`StateFlow` is the modern, coroutine-native approach. It works seamlessly with `collectAsStateWithLifecycle` in Compose, respects the Compose lifecycle, and avoids the overhead of `LiveData`'s observer registration.

### Why Turbine for ViewModel tests?
Turbine makes `Flow` testing concise and readable. Without it, you'd need to launch coroutines manually and cancel collectors — Turbine handles that boilerplate and provides better error messages.

### Why MockK over Mockito?
MockK is Kotlin-first: it handles `suspend` functions, coroutines, and `object`s natively without extra setup.

### Search implementation
Search is done client-side after the initial load — filtering in memory against the cached list. This avoids unnecessary API calls and provides instant results. GitHub's public API does support server-side search, but for this use case (a fixed org, ≤100 repos), local filtering is faster and simpler.

### Pagination
The API is called with `per_page=100` (the GitHub max). Square has fewer than 100 repos as of mid-2024, so no pagination is needed. If the org were to grow beyond that, the next step would be to implement cursor/page-based pagination using `LazyColumn` scroll state + `PagingLibrary 3`.
