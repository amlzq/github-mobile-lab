# AGENTS.md

This document defines the working conventions for AI agents and contributors in this repository.

## 1. Project Context

GitHub Mobile Lab is a learning and comparison project that recreates GitHub Mobile features across multiple UI frameworks, including Flutter, Jetpack Compose, SwiftUI, and React Native.

The primary goal is to compare implementation approaches and framework differences while keeping the user-facing behavior and experience as consistent as practical.

When making changes:
- Treat the official GitHub Mobile app and the project documentation as the behavioral and visual references.
- Prefer consistency in product behavior across platform implementations.
- Keep framework-specific implementation details inside the relevant platform project.
- Do not introduce unrelated features or speculative product behavior.

## 2. Product and Feature Documentation

- Follow the product documentation standards and template defined in [`docs/product/feature-specification.md`](docs/product/feature-specification.md).
- Treat that template as the single source of truth for feature specification structure and required content.
- Do not duplicate the template's section names, structure, or detailed requirements in this file.
- If the template changes, follow the updated template without requiring corresponding changes to this file.
- Keep product documentation focused on observable product behavior. Put technical implementation details in the appropriate technical documentation.

## 3. Git Commit Messages

Write all commit messages according to [Conventional Commits](https://www.conventionalcommits.org/).

Use this format:

```text
<type>[optional scope]: <description>

[optional body]

[optional footer(s)]
```

Common types:
- `feat`: add or change user-facing functionality
- `fix`: fix a bug
- `docs`: documentation-only changes
- `refactor`: code change that neither fixes a bug nor adds a feature
- `perf`: performance improvement
- `test`: add or update tests
- `build`: build system or dependency changes
- `ci`: CI configuration changes
- `chore`: maintenance tasks
- `style`: formatting or style-only changes with no logic impact

Examples:

```text
feat(search): add repository search
fix(flutter): preserve search query on back navigation
docs(product): add search feature specification
refactor(compose): extract repository result item
test(swiftui): cover empty search state
```

Additional rules:
- Use only the following scopes: `compose`, `flutter`, `react-native`, `swiftui`.
- Scope is optional. Omit it when a change affects multiple platforms or is not platform-specific.
- Use imperative, concise descriptions; do not end the subject with a period.
- Keep the subject clear and preferably under 72 characters.
- Do not combine unrelated changes in one commit.
- Breaking changes must use `!` after the type/scope or include a `BREAKING CHANGE:` footer.

## 4. Cross-Platform Consistency and Design

- Implement the same documented feature requirements across supported platforms unless a platform limitation makes this impossible.
- Keep navigation outcomes, user-visible labels, loading behavior, empty states, error states, and interaction semantics aligned.
- Respect native platform conventions where they improve usability, but do not change the underlying product behavior without documenting the difference.
- If a platform-specific deviation is necessary, record the reason in the relevant implementation or feature documentation.
- Avoid sharing abstractions across platforms merely to make the code look identical. Prefer idiomatic solutions for each framework.
- Follow the design guidelines defined in [`docs/design/design-guidelines.md`](docs/design/design-guidelines.md).
- Treat that document as the single source of truth for shared design conventions and visual resources.
- Keep UI implementations consistent with the documented design guidelines across all supported platforms.
- Do not duplicate detailed design rules in this file.

## 5. Architecture and Code Quality

- Follow the architecture and conventions already established by the target platform project.
- Prefer small, focused changes and reuse existing components, utilities, and patterns where appropriate.
- Keep UI, business logic, data access, and platform integration responsibilities clearly separated.
- Avoid unnecessary dependencies, premature abstractions, and unrelated refactoring.
- Do not silently change public APIs, configuration formats, or shared contracts.
- Handle loading, success, empty, and error states explicitly where applicable.
- Keep secrets, access tokens, and personal credentials out of source code, documentation, logs, and commits. Use local environment configuration or the project's documented secret-injection mechanism.

## 6. Verification and Testing

Before considering a change complete:

- Run the formatter and static analysis appropriate for the affected platform.
- Run relevant unit, widget/UI, and integration tests when available.
- Build the affected target when practical.
- Verify the changed flow against the feature specification and reference screenshots.
- Check loading, empty, error, and success states for affected screens.
- Review the final diff for accidental changes, debug code, generated files, and secrets.

Do not claim that a command or test passed unless it was actually run and its result was checked. If a check cannot be run, state that clearly in the completion summary.

## 7. Dependencies and Generated Files

- Prefer existing dependencies and platform capabilities over adding a new package.
- Add a dependency only when it provides clear value; explain significant dependency choices in the change summary.
- Do not manually edit generated files. Update their source definitions and run the appropriate generator instead.
- Do not commit build outputs, local IDE state, caches, or machine-specific files unless the repository explicitly requires them.

## 8. Documentation and Repository Hygiene

- Keep documentation accurate, concise, and consistent with the current implementation.
- Use the existing documentation directories and naming conventions rather than creating parallel documentation structures.
- Update README files or setup instructions when commands, prerequisites, configuration, or project structure change.
- Prefer relative links for references within the repository.
- Keep examples runnable and placeholders clearly identifiable.

## 9. Agent Workflow

For each task:

1. Inspect the relevant project structure and existing documentation before editing.
2. Identify the affected feature, platform, and applicable specification.
3. Make the smallest coherent change that satisfies the request.
4. Add or update tests and documentation when needed.
5. Run relevant formatting, analysis, tests, and build checks.
6. Review the diff and report:
   - What changed
   - Which platforms or features were affected
   - What verification was run and its result
   - Any known limitations or follow-up work

When a feature is completed:
- Update the feature status table in the root `README.md` (`Features` section) to reflect the feature's completion.
- Keep the feature status table consistent with the actual implementation status across platforms.
- Do not mark a feature as completed on a platform until its implementation and relevant verification are complete.

If requirements are ambiguous and the ambiguity could materially change the implementation, ask one focused clarification question. Otherwise, follow established project conventions and state any important assumption.
