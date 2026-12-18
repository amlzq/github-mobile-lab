# Architecture

GitHub Mobile Compose follows the **Android recommended app architecture** with a feature-oriented UI structure.

The architecture is intentionally lightweight. It uses the platform-recommended separation of UI and data responsibilities (MVVM + unidirectional data flow), while introducing domain-level abstractions only when the complexity of a feature justifies them.

> **Note:** The project scaffold currently contains `MainActivity` and the Material 3 theme. This document defines the architecture that each feature follows as it is implemented.

## Architectural Principles

The project follows these principles:

* **MVVM-oriented UI architecture** (`Composable` → `ViewModel` → `Repository`)
* **Unidirectional data flow** (events up, state down)
* **Feature-first UI organization**
* **Type-first data organization**
* **Repository + Service (remote data source) data layer**
* **Hilt for dependency injection**
* **Navigation Compose for navigation**
* **Retrofit + OkHttp for HTTP communication**
* **kotlinx.serialization for JSON parsing**
* **StateFlow-based UI state** collected with `collectAsStateWithLifecycle`
* **Paging 3 for paginated lists**
* **Optional domain/use-case layer**
* **Minimal abstraction and incremental architecture**

## Directory Structure

```text
app/src/main/java/dev/zeaon/githubmobile/
├── GithubMobileApplication.kt
├── MainActivity.kt
│
├── ui/
│   ├── core/
│   │   ├── component/
│   │   └── themes/
│   │
│   ├── search/
│   │   ├── SearchScreen.kt
│   │   ├── SearchViewModel.kt
│   │   └── component/
│   │
│   ├── repository_detail/
│   │   ├── RepositoryDetailScreen.kt
│   │   ├── RepositoryDetailViewModel.kt
│   │   └── component/
│   │
│   ├── issue/
│   └── pull_request/
│
├── domain/
│   └── model/
│       ├── Repository.kt
│       ├── Issue.kt
│       ├── PullRequest.kt
│       └── User.kt
│
├── data/
│   ├── remote/
│   │   ├── api/
│   │   │   ├── GitHubApiService.kt
│   │   │   └── GitHubSearchService.kt
│   │   └── dto/
│   │       ├── RepositoryDto.kt
│   │       ├── IssueDto.kt
│   │       └── PullRequestDto.kt
│   │
│   └── repository/
│       ├── RepositoryRepository.kt
│       ├── IssueRepository.kt
│       └── PullRequestRepository.kt
│
├── core/
│   ├── network/
│   │   └── HttpClientFactory.kt
│   ├── error/
│   │   └── AppError.kt
│   └── result/
│       └── Result.kt
│
├── di/
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
│
└── navigation/
    └── GithubMobileNavHost.kt
```

The structure follows the Android architecture guidance of organizing the UI by feature while organizing reusable data infrastructure by type.

## UI Layer

The `ui/` directory contains user-facing features.

```text
ui/
├── core/
├── search/
├── repository_detail/
├── issue/
└── pull_request/
```

Each feature typically contains:

```text
<feature>/
├── <Feature>Screen.kt        # Composable entry point
├── <Feature>ViewModel.kt     # State holder
└── component/                # Feature-private composables
```

The main responsibilities are:

* Render UI.
* Handle user interaction.
* Observe application state.
* Trigger actions through the ViewModel.
* Present loading, error, empty, and success states.
* Coordinate navigation.

### Screens (Composables)

Screens are stateless composables responsible primarily for rendering state and forwarding events.

A Screen should avoid:

* Direct HTTP requests.
* Direct access to Retrofit services or repositories.
* Data parsing / DTO mapping.
* Complex business logic.

For example:

```text
SearchScreen
      ↓ (events)
SearchViewModel
      ↑ (uiState)
```

Screens receive plain lambda callbacks (`onRepositoryClick`, `onQueryChange`, ...) and a `UiState`, so they can be previewed and tested without a real ViewModel.

Stateful vs. stateless split:

```kotlin
@Composable
fun SearchRoute(
    onRepositoryClick: (owner: String, name: String) -> Unit,
) {
    val viewModel: SearchViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::onSearch,
        onRepositoryClick = onRepositoryClick,
    )
}
```

The `Route` composable is the only place that talks to the ViewModel; `Screen` is pure rendering.

### ViewModels

ViewModels contain presentation state and coordinate user actions.

A ViewModel is a `androidx.lifecycle.ViewModel` annotated with `@HiltViewModel`.

Typical responsibilities include:

* Search input state.
* Loading state.
* Error state.
* Pagination state.
* Refresh state.
* User-triggered actions.
* Calling repositories.
* Preparing data for the Screen.

The preferred flow is:

```text
Screen
 ↓
ViewModel
 ↓
Repository
 ↓
Service (API)
```

The ViewModel should not depend on HTTP implementation details.

### Unidirectional Data Flow

State flows down, events flow up:

```text
            ┌──────────────────────────────┐
            │        ViewModel             │
events →    │  MutableStateFlow<UiState>   │    → uiState
            └──────────────────────────────┘
```

Example state holder:

```kotlin
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repositoryRepository: RepositoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onSearch() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repositoryRepository.searchRepositories(_uiState.value.query)
                .onSuccess { repositories ->
                    _uiState.update { it.copy(repositories = repositories, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.toUiText(), isLoading = false) }
                }
        }
    }
}
```

UI state is exposed as an immutable data class or sealed interface, never as mutable state.

## Feature-first UI Organization

Features are organized by user-facing capability:

```text
ui/
├── search/
├── repository_detail/
├── issue/
├── pull_request/
└── ...
```

This makes the product structure easy to navigate and allows each GitHub capability to evolve independently.

For example:

```text
ui/search/
├── SearchScreen.kt
├── SearchViewModel.kt
└── component/
    ├── SearchBar.kt
    ├── RepositoryListItem.kt
    ├── IssueListItem.kt
    └── ...
```

Feature-specific composables remain inside the feature until there is a clear need for cross-feature reuse.

## Data Layer

The `data/` directory contains infrastructure for obtaining and managing application data.

```text
data/
├── remote/
│   ├── api/
│   └── dto/
└── repository/
```

The data layer is organized by **type**, rather than duplicating the complete data structure inside every feature.

This allows repositories and services to be reused by multiple ViewModels.

### Services (Remote Data Sources)

Services encapsulate communication with external systems.

For GitHub, this includes the REST API, implemented with Retrofit interfaces.

Example:

```text
SearchViewModel
        ↓
RepositoryRepository
        ↓
GitHubApiService
        ↓
GitHub REST API
```

Services are responsible for:

* Declaring endpoints and request shapes.
* Executing HTTP calls.
* Handling API-specific response details.
* Returning decoded DTOs to repositories.

Example:

```kotlin
interface GitHubApiService {

    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
    ): SearchResponseDto
}
```

The shared HTTP infrastructure belongs in `core/network/`, while GitHub-specific endpoints belong in `data/remote/api/`.

### Repositories

Repositories provide the application's data-facing abstraction.

Responsibilities include:

* Coordinating one or more Services.
* Converting remote DTOs into domain models.
* Providing a stable API to ViewModels.
* Hiding data-source implementation details.
* Adding caching or local persistence when needed.

For example:

```text
SearchViewModel
        ↓
RepositoryRepository
        ↓
GitHubApiService
```

A repository may later combine multiple data sources:

```text
        ┌── GitHub API
Repository
        ├── Local Cache
        └── Database
```

The ViewModel does not need to know where the data originates.

Repositories return `kotlin.Result` (or a project `Result` wrapper) and expose `suspend` functions or `Flow`, so errors become explicit values rather than exceptions thrown across the UI boundary.

## Domain Models

The `domain/model/` package contains application-facing models.

For example:

```text
domain/model/
├── Repository.kt
├── Issue.kt
├── PullRequest.kt
└── User.kt
```

A domain model represents the data required by the application rather than mirroring the GitHub API response exactly.

For example:

```text
GitHub JSON
    ↓
RepositoryDto
    ↓
Repository
    ↓
ViewModel
    ↓
Screen
```

The separation between DTOs and domain models is intentional when it provides useful decoupling.

However, the project avoids unnecessary mapping or abstraction. If an additional model layer provides no practical value, it should not be introduced merely for architectural purity.

## Optional Domain / Use Case Layer

The project does not require every feature to have a dedicated domain or use-case layer.

Simple features can use:

```text
Screen
 ↓
ViewModel
 ↓
Repository
 ↓
Service
```

A domain/use-case abstraction can be introduced when:

* Business logic becomes complex.
* Multiple repositories must be coordinated.
* Logic is reused by multiple ViewModels.
* A business operation needs independent testing.
* The ViewModel becomes difficult to maintain.

For example:

```text
PullRequestScreen
        ↓
PullRequestViewModel
        ↓
LoadPullRequestDetailUseCase
        ↓
┌────────────────┬────────────────┐
PullRequestRepository   ReviewRepository
        ↓                       ↓
GitHub API               GitHub API
```

This keeps the architecture lightweight while still allowing complex features to evolve cleanly.

## State Management

The project uses **ViewModel + StateFlow** for state management:

* `MutableStateFlow` / `StateFlow` for UI state.
* `collectAsStateWithLifecycle()` to consume state in Compose.
* `viewModelScope` for coroutines tied to the ViewModel lifecycle.

The typical dependency flow is:

```text
Screen
 ↓
ViewModel
 ↓
Repository
 ↓
Service
 ↓
GitHub API
```

A Screen should react to state rather than manually managing asynchronous data flows.

Typical UI states include:

```text
initial
loading
success
empty
error
refreshing
loadingMore
```

For example:

```kotlin
sealed interface SearchUiState {
    data object Loading : SearchUiState
    data class Success(val repositories: List<Repository>) : SearchUiState
    data object Empty : SearchUiState
    data class Error(val message: UiText) : SearchUiState
}
```

The exact state representation should be chosen according to the requirements of the feature rather than enforced globally.

Compose-native state (`remember`, `rememberSaveable`, `mutableStateOf`) is reserved for UI-only concerns (scroll position, text field content, expanded/collapsed state) and is hoisted only when a parent needs it.

## Networking

The project uses **Retrofit + OkHttp** for HTTP communication, with **kotlinx.serialization** for JSON conversion.

The shared networking infrastructure belongs in:

```text
core/network/
└── HttpClientFactory.kt
```

Typical responsibilities include:

* OkHttp client configuration.
* Common request headers (`Accept: application/vnd.github+json`).
* Base URL handling (`https://api.github.com`).
* Authentication token injection.
* Network error conversion.

Example:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://api.github.com")
        .client(client)
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideGitHubApiService(retrofit: Retrofit): GitHubApiService =
        retrofit.create(GitHubApiService::class.java)
}
```

GitHub-specific API operations remain inside `data/remote/api/`.

The goal is to keep the networking infrastructure reusable without turning `core/` into a collection of GitHub-specific APIs.

## Pagination

Paginated lists (search results, issues, pull requests) use **Paging 3**:

* `PagingSource` lives in the data layer.
* `Pager` / `Flow<PagingData>` is exposed by repositories.
* ViewModels cache paging data with `cachedIn(viewModelScope)`.
* Screens render `LazyColumn` with `collectAsLazyPagingItems()`.

```text
Screen (collectAsLazyPagingItems)
    ↑
ViewModel (Flow<PagingData<T>>)
    ↑
Repository (Pager)
    ↑
PagingSource (GitHub API)
```

Manual pagination inside a ViewModel is acceptable for simple cases, but Paging 3 is preferred when the list is the main content of a screen.

## Dependency Injection

The project uses **Hilt** for dependency injection:

* `GithubMobileApplication` is annotated with `@HiltAndroidApp`.
* `MainActivity` is annotated with `@AndroidEntryPoint`.
* ViewModels are annotated with `@HiltViewModel` and use constructor `@Inject`.
* Modules provide networking and repository instances.

The typical dependency flow is:

```text
Screen
 ↓
@HiltViewModel ViewModel
 ↓
Repository (@Inject constructor)
 ↓
Service (Retrofit interface)
 ↓
GitHub API
```

Modules live in:

```text
di/
├── NetworkModule.kt
└── RepositoryModule.kt
```

A Screen should react to state rather than manually managing asynchronous data flows.

## Routing

Navigation is managed by **Navigation Compose**.

Route configuration is centralized under:

```text
navigation/
└── GithubMobileNavHost.kt
```

Type-safe routes use `kotlinx.serialization`:

```kotlin
@Serializable
data object SearchRoute

@Serializable
data class RepositoryDetailRoute(
    val owner: String,
    val name: String,
)
```

Example routes:

```text
/search
/repositories/{owner}/{name}
/repositories/{owner}/{name}/issues
/repositories/{owner}/{name}/pulls
/users/{login}
```

Routes should generally pass stable identifiers rather than large application objects.

For example:

```text
/repositories/flutter/flutter
```

is preferred over passing an entire `Repository` instance through navigation state.

This also makes deep linking easier to support later.

## Core

The `core/` package contains infrastructure that is independent of individual features.

Typical areas include:

```text
core/
├── network/
├── error/
├── result/
└── storage/
```

### Network

Shared HTTP and networking infrastructure (OkHttp client factory, interceptors, converters).

### Error

Application-level error types and error mapping.

Examples:

```text
NetworkError
UnauthorizedError
ServerError
ParsingError
```

Errors are converted to a UI-friendly representation (`UiText` backed by string resources) at the boundary between data and UI layers.

### Result

A thin wrapper around `kotlin.Result` conventions, used by repositories to make success and failure explicit.

### Storage

Persistence infrastructure introduced when required by a feature.

Examples:

```text
DataStore (preferences, tokens)
Room (offline cache)
```

Storage should not be introduced merely because the directory exists. It should be added when a real product requirement needs persistence.

## Shared UI

The `ui/core/` package contains reusable UI infrastructure shared by multiple features.

Examples:

```text
ui/core/component/
├── AppLoadingIndicator.kt
├── AppErrorView.kt
└── AppEmptyView.kt
```

The `ui/themes/` package holds the Material 3 theme (`Color.kt`, `Type.kt`, `Theme.kt`), including dynamic color support on Android 12+.

A composable should only be promoted to shared UI when its reuse across features is clear.

Feature-specific composables remain local to the feature.

## Config

Application-level configuration such as:

```text
Environment configuration
Build configuration
API configuration
Feature flags
```

is provided through `BuildConfig` or Hilt qualifiers.

Configuration that is specific to a single feature should remain within that feature or the data layer.

## Dependency Rules

The project follows these dependency rules:

### UI depends on data-facing abstractions

```text
Screen
 ↓
ViewModel
 ↓
Repository
```

Screens and ViewModels should not directly depend on concrete HTTP implementations (Retrofit services, DTOs).

### Repository depends on Services

```text
Repository
 ↓
Service
```

Repositories coordinate and abstract data sources, while Services handle communication with external systems.

### Domain models remain implementation-independent

```text
Domain Model
    ↑
Data
    ↑
Service
```

Domain models should not depend on Compose UI, Android framework types, or HTTP implementation details.

### Core remains independent

```text
Features
   ↓
Core

Core
   ✕
Features
```

Core infrastructure must not depend on individual features.

## Feature Development

Development follows a **vertical, feature-driven workflow**.

Features are implemented from data source to UI rather than building the entire application layer-by-layer.

For example:

```text
Search

GitHub API
    ↓
GitHubApiService
    ↓
RepositoryRepository
    ↓
SearchViewModel
    ↓
SearchScreen
```

A feature should be considered complete only when its user-facing flow is functional, including relevant loading, empty, error, refresh, and pagination states.

## Architecture Evolution

The architecture is intentionally incremental.

A feature may start with:

```text
Screen
 ↓
ViewModel
 ↓
Repository
 ↓
Service
```

and evolve into:

```text
Screen
 ↓
ViewModel
 ↓
UseCase
 ↓
Repository
 ↓
Service
```

when complexity requires it.

Similarly, caching, local persistence, additional repositories, and more sophisticated domain abstractions should be introduced only when real requirements justify them.

The project avoids architecture for architecture's sake.

## Testing

The architecture is designed to keep the layers independently testable:

* **ViewModel tests** — JUnit + coroutines-test, verifying state transitions and event handling with fake repositories.
* **Repository tests** — JUnit + MockWebServer, verifying DTO-to-domain mapping and error handling.
* **Screen tests** — `createComposeRule()` with Compose UI test, rendering screens with fake state.
* **Paging tests** — verifying `PagingSource` load behavior.

Tests mirror the source layout under `src/test/` and `src/androidTest/`.

## Cross-Framework Comparison

GitHub Mobile Lab implements the same product features using:

```text
Flutter
Jetpack Compose
SwiftUI
React Native
```

The goal is **not** to force all four implementations into the same directory structure or architecture.

Each implementation should follow the conventions and recommended practices of its own ecosystem.

For Jetpack Compose, this means using the architecture described in this document.

The same feature can therefore be compared conceptually:

```text
Search

Flutter
Widget
ViewModel
Repository
Service

Jetpack Compose
Composable
ViewModel
Repository
Service

SwiftUI
View
Observable/ViewModel
Repository
Service

React Native
Component
State / ViewModel pattern
Repository
Service
```

The important invariant is the **product behavior and feature scope**, not identical implementation details.

## Architectural Philosophy

The project follows this principle:

> **Use Android's recommended app architecture as the baseline, organize UI by feature, organize shared data infrastructure by type, and introduce additional abstractions only when complexity justifies them.**

The architecture should remain understandable to a developer encountering the project for the first time.

The purpose of this project is to explore and compare real mobile engineering approaches, not to maximize architectural layers.

## References
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [Compose UI Architecture](https://developer.android.com/develop/ui/compose/architecture)