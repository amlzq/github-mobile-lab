# Architecture

GitHub Mobile Flutter follows the **Flutter recommended architecture** with a feature-oriented UI structure.

The architecture is intentionally lightweight. It uses Flutter's recommended separation of UI and data responsibilities, while introducing domain-level abstractions only when the complexity of a feature justifies them.

## Architectural Principles

The project follows these principles:

* **MVVM-oriented UI architecture**
* **Feature-first UI organization**
* **Type-first data organization**
* **Repository + Service data layer**
* **Riverpod for state management and dependency injection**
* **go_router for navigation**
* **`package:http` for HTTP communication**
* **Optional domain/use-case layer**
* **Minimal abstraction and incremental architecture**

## Directory Structure

```text
lib/
├── ui/
│   ├── core/
│   │   ├── ui/
│   │   │   └── widgets/
│   │   └── themes/
│   │
│   ├── search/
│   │   ├── view_models/
│   │   │   └── search_viewmodel.dart
│   │   └── widgets/
│   │       ├── search_screen.dart
│   │       └── repository_list_item.dart
│   │
│   ├── repository_detail/
│   │   ├── view_models/
│   │   └── widgets/
│   │
│   ├── issue/
│   │   ├── view_models/
│   │   └── widgets/
│   │
│   └── pull_request/
│       ├── view_models/
│       └── widgets/
│
├── domain/
│   └── models/
│       ├── repository.dart
│       ├── issue.dart
│       ├── pull_request.dart
│       └── user.dart
│
├── data/
│   ├── repositories/
│   │   ├── repository_repository.dart
│   │   ├── issue_repository.dart
│   │   └── pull_request_repository.dart
│   │
│   ├── services/
│   │   ├── github_api_service.dart
│   │   └── github_search_service.dart
│   │
│   └── model/
│       ├── repository_api_model.dart
│       ├── issue_api_model.dart
│       └── pull_request_api_model.dart
│
├── config/
├── utils/
├── routing/
│   └── router.dart
│
└── main.dart
```

The structure follows the Flutter architecture guidance of organizing the UI by feature while organizing reusable data infrastructure by type.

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
├── view_models/
└── widgets/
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
* Direct access to Services.
* Data parsing.
* Complex business logic.

For example:

```text
SearchScreen
        ↓
SearchViewModel
```

The UI reacts to ViewModel state rather than directly managing application data.

### ViewModels

ViewModels contain presentation state and coordinate user actions.

Riverpod is used to implement ViewModels and their associated state.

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
```

The ViewModel should not depend on HTTP implementation details.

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
├── view_models/
│   └── search_viewmodel.dart
└── widgets/
    ├── search_screen.dart
    └── code_list_item.dart
    └── issue_list_item.dart
    └── repository_list_item.dart
    └── ...
```

Feature-specific widgets remain inside the feature until there is a clear need for cross-feature reuse.

## Data Layer

The `data/` directory contains infrastructure for obtaining and managing application data.

```text
data/
├── repositories/
├── services/
└── model/
```

The data layer is organized by **type**, rather than duplicating the complete data structure inside every feature.

This allows repositories and services to be reused by multiple ViewModels.

### Services

Services encapsulate communication with external systems.

For GitHub, this includes the REST API.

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

* Building HTTP requests.
* Calling remote endpoints.
* Handling API-specific response details.
* Returning decoded or mapped data to repositories.

The shared HTTP infrastructure belongs in `core/`, while GitHub-specific endpoints belong in the data layer.

### Repositories

Repositories provide the application's data-facing abstraction.

Responsibilities include:

* Coordinating one or more Services.
* Converting remote data into application models.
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

## Domain Models

The `domain/models/` directory contains application-facing models.

For example:

```text
domain/models/
├── repository.dart
├── issue.dart
├── pull_request.dart
└── user.dart
```

A domain model represents the data required by the application rather than mirroring the GitHub API response exactly.

For example:

```text
GitHub JSON
    ↓
SearchApiModel
    ↓
Repository
    ↓
ViewModel
    ↓
View
```

The separation between API models and application models is intentional when it provides useful decoupling.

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
┌───────────────┬───────────────┐
PullRequestRepository   ReviewRepository
        ↓                       ↓
GitHub API               GitHub API
```

This keeps the architecture lightweight while still allowing complex features to evolve cleanly.

## State Management

The project uses **Riverpod** for:

* State management.
* Dependency injection.
* Provider composition.
* Lifecycle management.

The typical dependency flow is:

```text
View
 ↓
Riverpod ViewModel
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

## Networking

The project uses Dart's **`package:http`** for HTTP communication.

The shared networking infrastructure belongs in:

```text
core/
└── network/
```

Typical responsibilities include:

* HTTP client configuration.
* Common request headers.
* Base URL handling.
* Request/response utilities.
* Network error conversion.

GitHub-specific API operations remain inside feature-relevant Services.

For example:

```text
core/network/
└── http_client.dart

data/services/
├── github_api_service.dart
└── github_search_service.dart
```

The goal is to keep the networking infrastructure reusable without turning `core/` into a collection of GitHub-specific APIs.

## Routing

Navigation is managed by **go_router**.

Route configuration is centralized under:

```text
routing/
└── router.dart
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
/repositories/flutter/flutter
```

is preferred over passing an entire `Repository` instance through navigation state.

This also makes deep linking easier to support later.

## Core

The `core/` directory contains infrastructure that is independent of individual features.

Typical areas include:

```text
core/
├── network/
├── error/
├── storage/
└── utils/
```

### Network

Shared HTTP and networking infrastructure.

### Error

Application-level error types and error mapping.

Examples:

```text
NetworkException
UnauthorizedException
ServerException
ParsingException
```

### Storage

Persistence infrastructure introduced when required by a feature.

Examples:

```text
Secure storage
Preferences
Local cache
Database
```

Storage should not be introduced merely because the directory exists. It should be added when a real product requirement needs persistence.

### Utils

Small, genuinely reusable utilities.

`utils/` should not become a general-purpose dumping ground. Code should remain close to the feature that owns it until reuse is demonstrated.

## Shared UI

The `ui/core/` directory contains reusable UI infrastructure shared by multiple features.

Examples:

```text
ui/core/ui/widgets/
├── app_loading_view.dart
├── app_error_view.dart
└── app_empty_view.dart
```

A component should only be promoted to shared UI when its reuse across features is clear.

Feature-specific widgets remain local to the feature.

## Config

The `config/` directory contains application-level configuration.

Examples include:

```text
Environment configuration
Build configuration
API configuration
Feature flags
```

Configuration that is specific to a single feature should remain within that feature or the data layer.

## Utils

The top-level `utils/` directory is reserved for application-wide utilities that do not naturally belong to UI, data, domain, or networking.

Utilities should remain small and focused.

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

Views and ViewModels should not directly depend on concrete HTTP implementations.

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

Domain models should not depend on Flutter UI or HTTP implementation details.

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
SearchScreen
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

For Flutter, this means using the architecture described in this document.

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

> **Use Flutter's recommended architecture as the baseline, organize UI by feature, organize shared data infrastructure by type, and introduce additional abstractions only when complexity justifies them.**

The architecture should remain understandable to a developer encountering the project for the first time.

The purpose of this project is to explore and compare real mobile engineering approaches, not to maximize architectural layers.

## References
- [Architecting Flutter apps](https://docs.flutter.dev/app-architecture)