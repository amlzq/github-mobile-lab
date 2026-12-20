# Architecture

GitHub Mobile SwiftUI follows the **Apple/SwiftUI recommended architecture** with a feature-oriented UI structure.

The architecture is intentionally lightweight. It uses SwiftUI's model-data separation of UI and data responsibilities (`@Observable` + unidirectional data flow), while introducing domain-level abstractions only when the complexity of a feature justifies them.

> **Note:** The project scaffold currently contains `GitHubMobileApp.swift` and `ContentView.swift`. This document defines the architecture that each feature follows as it is implemented.

## Architectural Principles

The project follows these principles:

* **MVVM-oriented UI architecture** (`View` → `Observable ViewModel` → `Repository`)
* **Unidirectional data flow** (state down, actions up)
* **Feature-first UI organization**
* **Type-first data organization**
* **Repository + Service data layer**
* **`@Observable` (Observation framework) for view models and state management**
* **`@Environment` for dependency injection**
* **`NavigationStack` with value-based destinations for navigation**
* **URLSession + async/await for HTTP communication**
* **`Codable` for JSON parsing**
* **Optional domain/use-case layer**
* **Minimal abstraction and incremental architecture**

## Directory Structure

```text
GitHubMobile/
├── GitHubMobileApp.swift
├── RootView.swift
│
├── Features/
│   ├── Search/
│   │   ├── SearchView.swift
│   │   ├── SearchViewModel.swift
│   │   └── Components/
│   │
│   ├── RepositoryDetail/
│   │   ├── RepositoryDetailView.swift
│   │   ├── RepositoryDetailViewModel.swift
│   │   └── Components/
│   │
│   ├── Issue/
│   └── PullRequest/
│
├── Domain/
│   └── Models/
│       ├── Repository.swift
│       ├── Issue.swift
│       ├── PullRequest.swift
│       └── User.swift
│
├── Data/
│   ├── Remote/
│   │   ├── GitHubAPIService.swift
│   │   ├── GitHubSearchService.swift
│   │   └── DTO/
│   │       ├── RepositoryDTO.swift
│   │       ├── IssueDTO.swift
│   │       └── PullRequestDTO.swift
│   │
│   └── Repositories/
│       ├── RepositoryRepository.swift
│       ├── IssueRepository.swift
│       └── PullRequestRepository.swift
│
├── Core/
│   ├── Network/
│   │   └── GitHubAPIClient.swift
│   ├── Error/
│   │   └── AppError.swift
│   └── Storage/
│
└── DesignSystem/
    ├── Components/
    └── Theme/
```

The structure follows the SwiftUI guidance of organizing the UI by feature while organizing reusable data infrastructure by type.

## UI Layer

The `Features/` directory contains user-facing features.

```text
Features/
├── Search/
├── RepositoryDetail/
├── Issue/
└── PullRequest/
```

Each feature typically contains:

```text
<Feature>/
├── <Feature>View.swift        # SwiftUI entry point
├── <Feature>ViewModel.swift   # @Observable state holder
└── Components/                # Feature-private views
```

The main responsibilities are:

* Render UI.
* Handle user interaction.
* Observe application state.
* Trigger actions through the ViewModel.
* Present loading, error, empty, and success states.
* Coordinate navigation.

### Views

Views are responsible primarily for rendering state.

A View should avoid:

* Direct HTTP requests.
* Direct access to Services or repositories.
* Data parsing / DTO mapping.
* Complex business logic.

For example:

```text
SearchView
      ↓ (actions)
SearchViewModel
      ↑ (state)
```

The View observes the ViewModel through SwiftUI's tracking mechanism rather than manually subscribing to state changes.

### ViewModels

ViewModels contain presentation state and coordinate user actions.

A ViewModel is a plain class annotated with the **`@Observable`** macro (Observation framework, iOS 17+).

Typical responsibilities include:

* Search input state.
* Loading state.
* Error state.
* Pagination state.
* Refresh state.
* User-triggered actions.
* Calling repositories.
* Preparing data for the View.

The preferred flow is:

```text
View
 ↓
ViewModel
 ↓
Repository
 ↓
Service (API)
```

The ViewModel should not depend on HTTP implementation details.

### Unidirectional Data Flow

State flows down, actions flow up:

```text
            ┌──────────────────────────────┐
            │   @Observable ViewModel      │
actions →   │   var state: Property        │    → state read by View
            └──────────────────────────────┘
```

Example state holder:

```swift
@Observable
final class SearchViewModel {
    var query = ""
    private(set) var repositories: [Repository] = []
    private(set) var isLoading = false
    private(set) var error: AppError?

    private let repository: RepositoryRepository

    init(repository: RepositoryRepository) {
        self.repository = repository
    }

    func search() async {
        isLoading = true
        defer { isLoading = false }
        do {
            repositories = try await repository.searchRepositories(matching: query)
            error = nil
        } catch {
            self.error = AppError(from: error)
        }
    }
}
```

Observable properties are exposed as `var` and tracked automatically; only ViewModel-owned mutable state is public. Derived or internal state uses `private(set)`.

## Feature-first UI Organization

Features are organized by user-facing capability:

```text
Features/
├── Search/
├── RepositoryDetail/
├── Issue/
├── PullRequest/
└── ...
```

This makes the product structure easy to navigate and allows each GitHub capability to evolve independently.

For example:

```text
Features/Search/
├── SearchView.swift
├── SearchViewModel.swift
└── Components/
    ├── SearchBar.swift
    ├── RepositoryListItem.swift
    ├── IssueListItem.swift
    └── ...
```

Feature-specific views remain inside the feature until there is a clear need for cross-feature reuse.

## Data Layer

The `Data/` directory contains infrastructure for obtaining and managing application data.

```text
Data/
├── Remote/
│   ├── GitHubAPIService.swift
│   ├── GitHubSearchService.swift
│   └── DTO/
└── Repositories/
```

The data layer is organized by **type**, rather than duplicating the complete data structure inside every feature.

This allows repositories and services to be reused by multiple ViewModels.

### Services

Services encapsulate communication with external systems.

For GitHub, this includes the REST API, implemented with `URLSession` + async/await.

Example:

```text
SearchViewModel
        ↓
RepositoryRepository
        ↓
GitHubSearchService
        ↓
GitHub REST API
```

Services are responsible for:

* Declaring endpoint request shapes.
* Executing HTTP calls.
* Handling API-specific response details.
* Returning decoded DTOs to repositories.

Example:

```swift
struct GitHubSearchService {
    let client: GitHubAPIClient

    func searchRepositories(query: String, page: Int) async throws -> SearchResponseDTO {
        try await client.get(
            "search/repositories",
            query: ["q": query, "page": page, "per_page": 30]
        )
    }
}
```

The shared HTTP infrastructure belongs in `Core/Network/`, while GitHub-specific endpoints belong in `Data/Remote/`.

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
GitHubSearchService
```

A repository may later combine multiple data sources:

```text
        ┌── GitHub API
Repository
        ├── Local Cache
        └── Database
```

The ViewModel does not need to know where the data originates.

Repositories expose `async throws` functions (or `AsyncSequence` when streaming is appropriate), so errors surface through Swift concurrency rather than being silently swallowed across the UI boundary.

## Domain Models

The `Domain/Models/` directory contains application-facing models.

For example:

```text
Domain/Models/
├── Repository.swift
├── Issue.swift
├── PullRequest.swift
└── User.swift
```

A domain model represents the data required by the application rather than mirroring the GitHub API response exactly.

For example:

```text
GitHub JSON
    ↓
RepositoryDTO
    ↓
Repository
    ↓
ViewModel
    ↓
View
```

The separation between DTOs and domain models is intentional when it provides useful decoupling.

However, the project avoids unnecessary mapping or abstraction. If an additional model layer provides no practical value, it should not be introduced merely for architectural purity.

## Optional Domain / Use Case Layer

The project does not require every feature to have a dedicated domain or use-case layer.

Simple features can use:

```text
View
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
PullRequestView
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

The project uses the **Observation framework (`@Observable`)** for state management:

* `@State` owns a ViewModel at the feature root and keeps it alive.
* `@Bindable` creates bindings to an observable object's properties (text fields, toggles).
* `@Environment` passes shared dependencies (repositories, services) down the view tree.

The typical dependency flow is:

```text
View
 ↓
@Observable ViewModel
 ↓
Repository
 ↓
Service
 ↓
GitHub API
```

A View should react to state rather than manually managing asynchronous data flows.

Typical states include:

```text
initial
loading
success
empty
error
refreshing
loadingMore
```

The exact state representation should be chosen according to the requirements of the feature rather than enforced globally.

SwiftUI-native local state (`@State`, `@Binding`) is reserved for UI-only concerns (scroll position, text field content, sheet presentation) and is hoisted only when a parent needs it.

## Networking

The project uses **URLSession with async/await** for HTTP communication.

The shared networking infrastructure belongs in:

```text
Core/Network/
└── GitHubAPIClient.swift
```

Typical responsibilities include:

* URL session configuration.
* Common request headers (`Accept: application/vnd.github+json`).
* Base URL handling (`https://api.github.com`).
* Authentication token injection.
* Network error conversion.

Example:

```swift
struct GitHubAPIClient {
    let session: URLSession
    let baseURL = URL(string: "https://api.github.com")!

    func get<T: Decodable>(_ path: String, query: [String: Int]) async throws -> T {
        var request = URLRequest(url: baseURL.appending(path: path))
        request.setValue("application/vnd.github+json", forHTTPHeaderField: "Accept")
        // ... build query items, execute with URLSession.data(for:)
    }
}
```

GitHub-specific API operations remain inside `Data/Remote/`.

The goal is to keep the networking infrastructure reusable without turning `Core/` into a collection of GitHub-specific APIs.

JSON is parsed with **`Codable`**: DTOs are `Codable` structs in `Data/Remote/DTO/`, and mapping to domain models happens in repositories.

## Dependency Injection

The project uses SwiftUI's **environment** for dependency injection:

* Services and repositories are created once at the app root.
* ViewModels receive dependencies through their initializer.
* `@Environment` exposes shared dependencies to feature views when needed.

The typical dependency flow is:

```text
GitHubMobileApp
 ↓ (creates)
GitHubAPIClient → Services → Repositories
 ↓ (injects)
Feature View → @Observable ViewModel
```

Dependencies are injected explicitly through initializers rather than resolved globally, so each layer remains testable with mocks and fakes.

## Navigation

Navigation is managed by **NavigationStack** with value-based, type-safe destinations.

Navigation configuration is centralized under:

```text
GitHubMobile/
└── RootView.swift
```

Destinations are declared once and driven by hashable route values:

```swift
enum Route: Hashable {
    case repositoryDetail(owner: String, name: String)
    case issues(owner: String, name: String)
    case pullRequests(owner: String, name: String)
    case user(login: String)
}
```

Example routes:

```text
/search
/repositories/:owner/:name
/repositories/:owner/:name/issues
/repositories/:owner/:name/pulls
/users/:login
```

Routes should generally pass stable identifiers rather than large application objects.

For example:

```text
Route.repositoryDetail(owner: "flutter", name: "flutter")
```

is preferred over passing an entire `Repository` instance through navigation state.

This also makes deep linking easier to support later.

Sheets and full-screen presentations follow the same rule: navigate by value, not by object.

## Core

The `Core/` directory contains infrastructure that is independent of individual features.

Typical areas include:

```text
Core/
├── Network/
├── Error/
└── Storage/
```

### Network

Shared HTTP and networking infrastructure (URL session configuration, request building, token injection).

### Error

Application-level error types and error mapping.

Examples:

```text
NetworkError
UnauthorizedError
ServerError
ParsingError
```

Errors are converted to a UI-friendly representation at the boundary between data and UI layers.

### Storage

Persistence infrastructure introduced when required by a feature.

Examples:

```text
UserDefaults (preferences)
Keychain (tokens)
Core Data / SwiftData (offline cache)
```

Storage should not be introduced merely because the directory exists. It should be added when a real product requirement needs persistence.

## Shared UI

The `DesignSystem/` directory contains reusable UI infrastructure shared by multiple features.

Examples:

```text
DesignSystem/Components/
├── AppLoadingView.swift
├── AppErrorView.swift
└── AppEmptyView.swift
```

A view should only be promoted to shared UI when its reuse across features is clear.

Feature-specific views remain local to the feature.

## Config

Application-level configuration such as:

```text
Environment configuration
Build configuration
API configuration
Feature flags
```

is provided through build settings (`.xcconfig` files) or Swift constants compiled per build configuration.

Configuration that is specific to a single feature should remain within that feature or the data layer.

## Dependency Rules

The project follows these dependency rules:

### UI depends on data-facing abstractions

```text
View
 ↓
ViewModel
 ↓
Repository
```

Views and ViewModels should not directly depend on concrete HTTP implementations (`URLSession`, DTOs).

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

Domain models should not depend on SwiftUI, framework view types, or HTTP implementation details.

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
GitHubSearchService
    ↓
RepositoryRepository
    ↓
SearchViewModel
    ↓
SearchView
```

A feature should be considered complete only when its user-facing flow is functional, including relevant loading, empty, error, refresh, and pagination states.

## Architecture Evolution

The architecture is intentionally incremental.

A feature may start with:

```text
View
 ↓
ViewModel
 ↓
Repository
 ↓
Service
```

and evolve into:

```text
View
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

* **ViewModel tests** — XCTest + Swift Testing, verifying state transitions and event handling with fake repositories.
* **Repository tests** — XCTest with URLProtocol stubs (or a mocked `GitHubAPIClient`), verifying DTO-to-domain mapping and error handling.
* **View tests** — SwiftUI previews and UI tests, rendering views with fake state.

Tests mirror the source layout under the test targets of the Xcode project.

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

For SwiftUI, this means using the architecture described in this document.

The same feature can therefore be compared conceptually:

```text
Search

Flutter
View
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
@Observable ViewModel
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

> **Use SwiftUI's model-data guidance as the baseline, organize UI by feature, organize shared data infrastructure by type, and introduce additional abstractions only when complexity justifies them.**

The architecture should remain understandable to a developer encountering the project for the first time.

The purpose of this project is to explore and compare real mobile engineering approaches, not to maximize architectural layers.

## References

- [SwiftUI documentation](https://developer.apple.com/documentation/swiftui)
- [Model data](https://developer.apple.com/documentation/swiftui/model-data)
- [Managing model data in your app](https://developer.apple.com/documentation/swiftui/managing-model-data-in-your-app)
- [App organization](https://developer.apple.com/documentation/swiftui/app-organization)
- [Navigation](https://developer.apple.com/documentation/swiftui/navigation)
