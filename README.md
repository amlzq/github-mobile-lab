# GitHub Mobile Lab

We recreate GitHub Mobile features in four frameworks to compare architecture,
developer experience, and performance. Each implementation follows its framework’s
conventions while keeping feature scope and user-visible behavior consistent.

## Getting Started

Choose a project and run it from its directory.

| Framework | Project | How to run |
| --- | --- | --- |
| Flutter | [github_mobile](apps/flutter/github_mobile/) | Run `flutter pub get`, then `flutter run`. |
| Jetpack Compose | [compose](apps/compose/) | Open the folder containing `settings.gradle.kts` in Android Studio and run `app`. |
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
