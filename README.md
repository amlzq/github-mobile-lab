# GitHub Mobile Lab

A cross-platform engineering playground for comparing architecture,
developer experience, and performance across four UI frameworks.

Each implementation follows its framework’s conventions and uses
**GitHub Mobile v1.280.0 (951)** as the reference for features,
visual design, and interactions.

## Getting Started

Choose a project and run it from its directory.

| Framework | Project | How to run |
| --- | --- | --- |
| Flutter | [github_mobile](apps/flutter/github_mobile/) | Run `flutter pub get`, then `flutter run`. |
| Jetpack Compose | [compose](apps/compose/GitHubMobile/) | Open the folder containing `settings.gradle.kts` in Android Studio and run `app`. |
| SwiftUI | [GitHubMobile](apps/swiftui/GitHubMobile/) | Open `GitHubMobile.xcodeproj` in Xcode and press ⌘R. |
| React Native | [GitHubMobile](apps/react-native/GitHubMobile/) | Run `npm ci`, then follow the [Android or iOS instructions](apps/react-native/GitHubMobile/README.md). |

## Features

⬜ Not started · 🚧 In progress · ✅ Completed

| Feature | Flutter | Jetpack Compose | SwiftUI | React Native |
| --- | --- | --- | --- | --- |
| App Shell | 🚧 | 🚧 | ⬜ | ⬜ |
| Home | 🚧 | 🚧 | ⬜ | ⬜ |
| Search | 🚧 | 🚧 | ⬜ | ⬜ |
| Repository Detail | ⬜ | ⬜ | ⬜ | ⬜ |
| Code Browser | ⬜ | ⬜ | ⬜ | ⬜ |
| Issues | ⬜ | ⬜ | ⬜ | ⬜ |
| Pull Requests | ⬜ | ⬜ | ⬜ | ⬜ |
| Diff Viewer | ⬜ | ⬜ | ⬜ | ⬜ |
| User Profile | ⬜ | ⬜ | ⬜ | ⬜ |
| Notifications | ⬜ | ⬜ | ⬜ | ⬜ |
| Authentication | ⬜ | ⬜ | ⬜ | ⬜ |

## Development Workflow

Define the feature → Design the UI → Prepare APIs if needed → Implement → Test and verify → Benchmark

## Benchmarks

We plan to compare startup time, frame times, and memory use by running the
same user flows in release builds on the same device for each OS.

## License

[MIT](LICENSE)
