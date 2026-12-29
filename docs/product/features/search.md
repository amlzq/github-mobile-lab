# Search

## 1. Overview

### 1.1 Description

Search lets the user find content across GitHub — code, repositories,
issues, pull requests, people, and organizations — from a single entry
screen. It supports an initial prompt, recent-search history, typeahead
suggestions, a grouped preview of results, and full category result
lists opened from "See ... more" links.

### 1.2 Scope

**Included**

- `S01` Search screen: empty prompt, recent searches, typeahead
  suggestions with keyboard, and grouped preview results.
- `S02` Category results screen: full result lists for Repositories,
  Issues, Pull Requests, People, Organizations, and Code.
- Search app bar controls: back, query field, clear (`X`), and overflow
  (`...`) menu with `Refresh`.
- Result item summaries (repository, issue, pull request, person,
  organization, and code snippet rows) and "See ... more" links.

**Excluded**

- Detail screens opened by tapping a result (repository, issue, pull
  request, person, organization, code file).
- Search qualifier syntax and query parsing rules.
- Search ranking, indexing, and backend/API behavior.
- Bottom navigation behavior (owned by the App Shell specification);
  only its observed presence during Search is documented here.

------------------------------------------------------------------------

## 2. Information Architecture

### 2.1 Screen Inventory

| Screen ID | Screen Name | Description |
| --------- | ----------- | ----------- |
| S01 | Search | Search entry screen with app bar (back, query field, overflow) and bottom navigation. Hosts the empty prompt, recent searches, typeahead suggestions, and grouped preview results as states of the same screen. |
| S02 | Category Results | Full-screen list of results for a single category, opened from a "See ... more" link in preview results. Title and item template vary by category: Repositories, Issues, Pull Requests, People, Organizations, or Code. |

### 2.2 Screen Hierarchy

```text
Search
└── S01 Search
    ├── Overflow menu ("..." → Refresh)
    ├── S02 Category Results — Repositories
    ├── S02 Category Results — Issues
    ├── S02 Category Results — Pull Requests
    ├── S02 Category Results — People
    ├── S02 Category Results — Organizations
    ├── S02 Category Results — Code
    └── Result detail screens (out of scope)
```

------------------------------------------------------------------------

## 3. User Flows

### 3.1 Open Search (Empty State)

**Goal:** Enter the Search screen before any query is typed.

**Steps:**

1. The user opens Search (from the Home app bar search action; entry
   from other screens is not shown).
2. The app bar shows a back arrow, a `Search GitHub` field, and an
   overflow (`...`) action (Observed).
3. The content area shows the centered prompt `Find your stuff.` and the
   description `Search all of GitHub for People, Repositories,
   Organizations, Issues, and Pull Requests.` with the bottom
   navigation bar visible and **Home** selected (Observed, `search.png`).

**Navigation:**

- Entry: Home app bar search icon (Observed as the entry point in Home;
  navigation itself is Inferred).
- Exit: Back arrow, or bottom navigation tab.
- Back behavior: Returns to the previous screen (Inferred).

### 3.2 View and Clear Recent Searches

**Goal:** Re-run or clear a previous search.

**Steps:**

1. The user focuses the empty `Search GitHub` field; a cursor appears at
   the start of the placeholder (Observed, `search-recent.png`).
2. A `Recent searches` header appears with a blue `CLEAR` action on the
   right, and previous queries are listed below (Observed: one row
   `videoplayer` with a diagonal arrow icon on the right).
3. Tapping a recent row is expected to populate the field and run that
   search (Inferred).
4. Tapping `CLEAR` is expected to remove the recent-search history
   (Inferred; resulting UI is Unknown).

**Navigation:**

- Entry: Focus the search field from `S01`.
- Exit: Select a recent query, tap `CLEAR`, or type a new query.
- Back behavior: Returns to the previous screen (Inferred).

### 3.3 Type a Query and Use Suggestions

**Goal:** Start searching and choose a scoped search suggestion.

**Steps:**

1. The user types a query (example `videoplayer`) (Observed).
2. A clear (`X`) icon appears inside the right side of the field next to
   the overflow (`...`) icon; the keyboard opens (Observed,
   `search-keyboard-expand.png`).
3. Below the app bar a vertical suggestion list is shown (Observed):
   - `Code with "videoplayer"` (code brackets icon)
   - `Repositories with "videoplayer"` (repository icon)
   - `Issues with "videoplayer"` (issue circle-dot icon)
   - `Pull Requests with "videoplayer"` (pull-request branch icon)
   - `People with "videoplayer"` (person icon)
   - `Organizations with "videoplayer"` (organization building icon)
   - `Jump to "videoplayer"` (right-arrow icon)
4. Above the keyboard, a row of tappable qualifier chips is visible:
   `repo`, `user`, `org`, `path`, and a partially clipped `symbo...`
   (Observed). Their behavior is Unknown; they are expected to insert or
   apply search qualifiers (Inferred).
5. Tapping a suggestion runs the search in that scope and shows preview
   results (Inferred). Tapping `Jump to "videoplayer"` is expected to
   navigate directly to the matching target (Inferred; target Unknown).

**Navigation:**

- Entry: Focus the search field and type.
- Exit: Submit the query or tap a suggestion.
- Back behavior: Back closes the keyboard first, then leaves Search
  (Inferred).

### 3.4 View Preview Results

**Goal:** Scan top results across categories from one screen.

**Steps:**

1. After submitting a query, the keyboard collapses and results appear
   grouped by category with bold section headers (Observed,
   `search-preview-*.png`).
2. Each result row shows category-specific metadata (Observed; see
   the result item tables below).
3. Each section ends with a `See ... more` row with a right chevron
   (Observed), for example `See 8.8k more repositories`,
   `See 23k more issues`, `See 19k more pull requests`,
   `See 21 more people`, `See 6 more organizations`, or
   `See more code results`.
4. The user scrolls vertically to see further sections; the app bar
   stays pinned (Observed, `search-preview-org.png` showing the People
   section scrolled above Organizations).
5. The user taps a result row to open its detail screen (Inferred; out
   of scope).

**Navigation:**

- Entry: Submit query or tap a suggestion from `S01`.
- Exit: Tap a result, tap `See ... more`, edit the query, tap back, or
  switch bottom navigation tab.
- Back behavior: Returns to the previous screen / suggestions (Inferred;
  whether the query and scroll position are preserved is Unknown).

### 3.5 Open Full Category Results

**Goal:** Browse all results for one category.

**Steps:**

1. The user taps a `See ... more` row at the end of a preview section
   (Observed link).
2. `S02` Category Results opens with a back arrow and the category title
   as the app bar title: `Repositories`, `Issues`, `Pull Requests`,
   `People`, `Organizations`, or `Code` (Observed in
   `search-more-*.png`).
3. The full list for that category is displayed using the same item
   template as the preview section (Observed).
4. The bottom navigation bar remains visible with **Home** selected
   (Observed).

**Navigation:**

- Entry: `See ... more` row in `S01` preview results.
- Exit: Back arrow returns to the preview results (Inferred).
- Back behavior: Returns to `S01` with preview results (Inferred).

### 3.6 Refresh via Overflow Menu

**Goal:** Refresh search content or recent searches.

**Steps:**

1. The user taps the overflow (`...`) action in the app bar (Observed).
2. A popup menu appears anchored to the top-right showing a single item:
   `Refresh` (Observed, `search-keyboard-collapse.png`).
3. Tapping `Refresh` triggers a refresh; the exact result and loading
   feedback are Unknown.

**Navigation:**

- Entry: `S01` app bar overflow.
- Exit: Select `Refresh` or dismiss the menu.
- Back behavior: Back dismisses the popup menu (Inferred).

------------------------------------------------------------------------

## 4. Screen Specifications

### 4.1 Search

**Screen ID:** S01

**Screenshot References:**

- `../../design/references/screenshots/search/search.png` — empty prompt.
- `../../design/references/screenshots/search/search-recent.png` — focused
  empty field with `Recent searches`.
- `../../design/references/screenshots/search/search-keyboard-expand.png` —
  query typed, suggestions shown, keyboard visible with qualifier chips.
- `../../design/references/screenshots/search/search-keyboard-collapse.png` —
  overflow menu open showing `Refresh`, keyboard hidden.
- `../../design/references/screenshots/search/search-preview-repo.png` —
  preview results, Repositories section followed by Issues.
- `../../design/references/screenshots/search/search-preview-issues.png` —
  Issues section followed by Pull Requests.
- `../../design/references/screenshots/search/search-preview-pr.png` —
  Pull Requests section followed by People.
- `../../design/references/screenshots/search/search-preview-people.png` —
  People section, with Organizations beginning below.
- `../../design/references/screenshots/search/search-preview-org.png` —
  preview results scrolled to People end and Organizations.
- `../../design/references/screenshots/search/search-preview-code.png` —
  Code section.
- `../../design/references/screenshots/search/search-preview-code2.png` —
  Code section scrolled to `See more code results`.

> Screenshots are captured on Android in light theme at 1080 × 2400 px.

#### Layout Structure

Top to bottom:

1. **System status bar** — time and indicators (device chrome).
2. **Search app bar** (pinned, white `#FFFFFF`):
   - Left: back arrow.
   - Center: query field — placeholder `Search GitHub` when empty, or the
     typed query; underlined by a thin gray line (Observed in recent and
     suggestions states).
   - Right of field: clear (`X`) icon, shown while a query is entered
     and the field is active (Observed in `search-keyboard-expand.png`
     and preview screenshots; not shown in `search-keyboard-collapse.png`
     while the overflow menu is open).
   - Far right: overflow (`...`) icon, accent blue.
3. **Content area** (state-dependent):
   - **Empty prompt state:** light gray background (`#EFF0F5`);
     vertically centered headline and two-line description.
   - **Recent searches state:** white block containing the
     `Recent searches` header row (`CLEAR` on the right) and recent query
     rows; remaining area below is light gray (`#EFF0F5`).
   - **Suggestions state:** white background; seven suggestion rows; a row
     of qualifier chips sits above the on-screen keyboard.
   - **Preview results state:** white background; vertically scrolling
     groups, each with a bold section header, result rows, and a
     `See ... more` row; thin horizontal dividers separate sections.
4. **Overlay — overflow menu:** white rounded popup with a shadow anchored
   below the app bar's right side; single item `Refresh`.
5. **On-screen keyboard** (device IME, Gboard shown): visible while
   typing; hidden when results are shown or the overflow menu is open.
6. **Bottom navigation bar** (visible in all Search states, fixed):
   - Four items: **Home** (selected, light-blue pill behind blue home
     icon), **Inbox**, **Explore**, **Copilot**.
   - System gesture bar at the bottom (device chrome).

#### UI Components

**App bar and global controls**

| Component | Content | Description |
| --------- | ------- | ----------- |
| Back arrow | Left arrow icon | Returns to the previous screen (Inferred). Dark gray/black icon. |
| Search field | Placeholder `Search GitHub`; typed query text | Single-line text input with a bottom hairline when active; blue text cursor. |
| Clear action | `X` icon | Appears inside the right edge of the field when a query is present; clears the query (Inferred). Dark gray icon. |
| Overflow action | Vertical three-dot icon | Accent-blue icon; opens the overflow popup menu. |
| Overflow menu item | `Refresh` | Single popup item in a white rounded surface; purpose and post-action UI Unknown. |

**Empty prompt state (`search.png`)**

| Component | Content | Description |
| --------- | ------- | ----------- |
| Headline | `Find your stuff.` | Bold, black, centered. |
| Description | `Search all of GitHub for People, Repositories, Organizations, Issues, and Pull Requests.` | Regular, gray, centered, two lines. |

**Recent searches state (`search-recent.png`)**

| Component | Content | Description |
| --------- | ------- | ----------- |
| Section header | `Recent searches` | Bold, black, left-aligned in white block. |
| Clear action | `CLEAR` | Accent-blue, uppercase text button on the right of the header. |
| Recent row | Query text, e.g. `videoplayer`; diagonal up-left arrow icon on the right | Left-aligned black query text; muted gray arrow icon indicates reusing the query (Inferred). |
| Empty area | — | Light gray background below the white recent block. |

**Suggestions state (`search-keyboard-expand.png`)**

| Component | Content | Description |
| --------- | ------- | ----------- |
| Suggestion row — Code | `Code with "videoplayer"` | Code-brackets `<>` leading icon; runs a code-scoped search (Inferred). |
| Suggestion row — Repositories | `Repositories with "videoplayer"` | Repository/book leading icon. |
| Suggestion row — Issues | `Issues with "videoplayer"` | Issue circle-dot leading icon. |
| Suggestion row — Pull Requests | `Pull Requests with "videoplayer"` | Pull-request branch leading icon. |
| Suggestion row — People | `People with "videoplayer"` | Person leading icon. |
| Suggestion row — Organizations | `Organizations with "videoplayer"` | Organization building leading icon. |
| Suggestion row — Jump | `Jump to "videoplayer"` | Right-arrow leading icon; direct navigation (Inferred; target Unknown). |
| Qualifier chips | `repo`, `user`, `org`, `path`, `symbo…` | Light rounded chips in a horizontal row above the keyboard; the last chip is clipped at the screen edge. Behavior Unknown (expected to insert search qualifiers, Inferred). |
| Keyboard | Gboard with suggestion/clipboard bar | Device keyboard with query echoed in the suggestion bar; not app-owned UI. |

**Preview result sections (`search-preview-*.png`)**

| Component | Content | Description |
| --------- | ------- | ----------- |
| Section header | `Code`, `Repositories`, `Issues`, `Pull Requests`, `People`, `Organizations` | Bold black title at the top of each result group. |
| Repository row | Owner `danylovolokh` / name `VideoPlayerManager`; description text; star count `3.1k` with star icon; language dot and name e.g. `Java`, `Python`, `C++`, `Objective-C` | Owner in gray with small circular avatar; repo name in bold black; gray description truncated with ellipsis; star count and language on a metadata line. |
| Issue row | Repo/number `choisungwook / portfolio #755`, age `2mo`, title `akbun-videoplayer`; labels and counters | Green circle-dot icon on the left; gray repo line with wrapped `#number` when long; age right-aligned; bold black title; label pills below when present; progress/comment counters with small outline icons. |
| Pull request row | Repo/number `xbmbc / xbmc #29698`, age `3d`, title, labels, status row | Green branch icon on the left; gray repo line; age right-aligned; bold black title; colored label pills; status row with `Checks`, `Reviews`, comment count. |
| People row | Circular avatar; display name e.g. `Arkadii Shvartsman`; username e.g. `dygy`; bio text | Display name bold black; username gray; bio regular black/gray, wrapping to multiple lines when present. |
| Organization row | Square/rounded sigil avatar; organization name e.g. `videoPlayer`, `VideoPlayer-Group`, `VideoPlayer-iOS`; handle below in gray | Name bold black; handle gray (often identical to the display name). |
| Code result block | Repository header with small owner avatar and `owner / repo`; bold file path e.g. `po/de.po`; snippet card | Card with rounded corners and light border; small file-type badge (e.g. `Gettext Catalog`, `Text`) with a dot; gray line-number gutter; monospaced code lines; matching terms highlighted with a yellow-tinted background and border; long lines truncated with ellipsis. |
| `See ... more` row | e.g. `See 8.8k more repositories`, `See 23k more issues`, `See 19k more pull requests`, `See 21 more people`, `See 6 more organizations`, `See more code results` | Bold black text left-aligned with a gray right chevron; opens `S02` for that category (Inferred). |
| Section divider | — | Thin light-gray line between sections. |

**Bottom navigation (shared)**

| Component | Content | Description |
| --------- | ------- | ----------- |
| Home | `Home` | Selected on all Search screenshots: blue filled home icon inside a light-blue pill (`#EEF6FF` approx.); dark label. |
| Inbox | `Inbox`, tray icon | Inactive gray icon and label. |
| Explore | `Explore`, telescope icon | Inactive gray icon and label. |
| Copilot | `Copilot`, Copilot head icon | Inactive gray icon and label. |

#### Visual Characteristics

- **Theme:** Both themes are required. The screenshots show only the
  light theme. Infer dark-theme colors from other dark-theme screens
  following the [design guidelines](../../design/design-guidelines.md#light-and-dark-themes).
- **Backgrounds:** App bar and result surfaces `#FFFFFF`; empty prompt and
  recent-list lower area `#EFF0F5`; dividers and hairlines light gray
  (`#EFF0F5` approx.); code snippet card gutter `#F6F7F8` approx.
- **Layout & alignment:**
  - App bar has a leading back arrow, a wide query field occupying most
    of the width, and a trailing overflow action.
  - Suggestion rows and result rows are left-aligned with consistent
    leading icon/avatar column and text starting at a fixed inset.
  - Ages and result counts are right-aligned; `See ... more` rows span
    the content width with a right chevron at the trailing edge.
  - Code blocks are inset with rounded bordered cards; line numbers sit in
    a fixed-width gutter separated from the code.
- **Typography:**
  - App bar title (category screens) and section headers: bold black.
  - Query text: regular black; placeholder `Search GitHub`: gray.
  - Empty prompt headline: large bold black; description: regular gray.
  - Suggestion and recent query text: regular black, larger body size.
  - Repo/issue/PR titles and people/org names: bold black; secondary
    metadata (owner, username, handle, repo line, age): gray.
  - Code: monospaced; line numbers lighter gray.
  - `CLEAR` and overflow icons: accent blue (`#0366D6` approx.).
- **Colors:**
  - Accent blue: approx. `#0366D6` (overflow icon, links, clear action).
  - Selected navigation pill: light blue `#EEF6FF` approx. with blue icon.
  - Label pills (Observed examples): filled blue (`Type: Fix`), orange
    (`Component: PVR`, `Component: Players`), yellow (`v23 Q*`),
    magenta/purple (`root`, `question`), neutral gray (`tauri`), and
    outlined/neutral counters such as `0 of 5`, `Checks`, `Reviews`.
  - Issue and PR leading icons: muted green.
  - Code match highlight: pale yellow fill with a slightly darker yellow
    border.
- **Icons & images:** Line icons for app bar actions and suggestion rows;
  circular avatars for people and repository owners; rounded-square sigil
  avatars for organizations; colored language dots on repository rows;
  badge dots on code snippet cards.
- **Borders, dividers, shapes:** Thin gray underline under the active
  search field; rounded popup menu with shadow for `Refresh`; rounded
  label pills and counters; rounded bordered snippet cards; circular
  avatars; pill-shaped selected bottom navigation indicator.

#### Data Display

| Field | Description | Example |
| ----- | ----------- | ------- |
| Search placeholder | Hint shown when the query field is empty | `Search GitHub` |
| Empty headline | Prompt before searching | `Find your stuff.` |
| Empty description | Scope explanation | `Search all of GitHub for People, Repositories, Organizations, Issues, and Pull Requests.` |
| Recent searches header | Section title | `Recent searches` |
| Clear action | Clears recent history | `CLEAR` |
| Recent query | Previously searched term | `videoplayer` |
| Suggestion rows | Scoped suggestions built from the query | `Repositories with "videoplayer"` |
| Jump suggestion | Direct jump entry | `Jump to "videoplayer"` |
| Repository owner / name | Owner account and repository name | `danylovolokh` / `VideoPlayerManager` |
| Repository description | Short description, truncated | `This is a project designed to help controlling Android MediaPlayer class...` |
| Repository stars | Star count with star icon | `3.1k`, `243`, `689`, `800` |
| Repository language | Colored dot + language name | `Java`, `Python`, `C++`, `Objective-C` |
| Issue reference | Owner/repo and issue number | `celluloid-camp / celluloid #445` |
| Pull request reference | Owner/repo and PR number | `CoreELEC / xbmc #105` |
| Age | Relative time right-aligned | `13d`, `3d`, `1y`, `2mo` |
| Labels | Colored pills on issues and PRs | `Type: Fix`, `Component: PVR`, `question`, `needs-triage`, `type/bug`, `area/cast`, `[DRAFT]` in title |
| Status counters | Checks, reviews, comments, progress | `✓ Checks`, `● Reviews`, `3`, `2`, `0 of 5` |
| Person display name / username / bio | Profile summary | `Revan` / `Revan84` / `VideoPlayer, Music Artist and sometimes full-stack developer..` |
| Organization name / handle | Organization summary | `VideoPlayer-Group` / `VideoPlayer-Group` |
| Code repository / file path | Owner/repo header and file path | `amule-project / amule`, `po/de.po` |
| Code snippet | File-type badge, line numbers, highlighted lines | `Gettext Catalog`, lines `1688`–`1690`, highlighted `Videoplayer` |
| See-more links | Link to full category list or more results | `See 8.8k more repositories`, `See 23k more issues`, `See 19k more pull requests`, `See 21 more people`, `See 6 more organizations`, `See more code results` |
| Overflow menu item | Single popup action | `Refresh` |

------------------------------------------------------------------------

## 5. Interaction & UI States

### 5.1 Interactions

| Component | Trigger | App Behavior | Result |
| --------- | ------- | ------------ | ------ |
| Back arrow | Tap | Leaves Search / returns to previous screen (Inferred) | Previous screen shown |
| Search field | Focus (tap) | Activates field, shows cursor and underline; recent searches shown when empty (Observed) | Recent searches list appears |
| Search field | Text input | Query is echoed in suggestions (`... with "query"`); clear (`X`) icon appears; keyboard opens (Observed) | Suggestion list updates |
| Clear (`X`) | Tap | Clears the query (Inferred) | Empty field / recent or suggestion state (Inferred) |
| Overflow (`...`) | Tap | Opens popup menu anchored top-right with `Refresh` (Observed) | Menu shown; keyboard hidden |
| `Refresh` | Tap | Refreshes content (Inferred) | Unknown |
| Recent row | Tap | Populates query and runs search (Inferred) | Results or suggestions shown (Unknown) |
| `CLEAR` | Tap | Clears recent-search history (Inferred) | Recent list removed (Inferred) |
| Suggestion row | Tap | Runs scoped search for that category and query (Inferred) | Preview results for the category shown (Inferred) |
| Suggestion row `Jump to` | Tap | Navigates directly to matching target (Inferred) | Target screen (Unknown) |
| Qualifier chip | Tap | Inserts or applies search qualifier (Inferred) | Query updated (Unknown) |
| Result row | Tap | Opens detail screen for that item (Inferred; out of scope) | Detail screen |
| `See ... more` row | Tap | Opens `S02` Category Results for that category (Observed link; navigation Inferred) | Full category list |
| Preview results / category list | Scroll | Vertical scroll with pinned app bar and fixed bottom navigation (Observed for preview; inferred for category) | More rows revealed |
| Bottom navigation item | Tap | Switches tab (Inferred; App Shell) | Selected tab shown |
| Keyboard back | System back | Hides keyboard first (Inferred) | Suggestions remain with keyboard collapsed |

### 5.2 UI States

| State | Description | Expected UI |
| ----- | ----------- | ----------- |
| Initial | Search opened, no query, field not focused | Back arrow, `Search GitHub` placeholder, overflow; centered `Find your stuff.` prompt on light gray background; bottom navigation with Home selected (Observed) |
| Focused / empty with history | Field focused, recent queries exist | Cursor in field; `Recent searches` header with `CLEAR` and recent rows (Observed) |
| Focused / empty without history | Field focused, no recent queries | Unknown; expected to show the empty prompt or nothing (Inferred) |
| Typing / suggestions | Query entered, keyboard visible | Seven suggestion rows and qualifier chips above keyboard (Observed) |
| Suggestions, keyboard hidden | Keyboard dismissed or overflow menu open | Suggestion list remains; overflow popup shows `Refresh` when opened (Observed) |
| Results preview | Search submitted | Grouped result sections with `See ... more` rows; app bar keeps query, `X`, and overflow (Observed) |
| Category results | Opened from `See ... more` | Titled full list (`Repositories`, `Issues`, `Pull Requests`, `People`, `Organizations`, or `Code`) with back arrow (Observed) |
| Loading | Search request in progress | Unknown |
| Empty results | Query matches nothing | Unknown |
| Error | Search request failed | Unknown |
| Refreshing | Refresh triggered from overflow menu | Unknown |

### 5.3 State Transitions

Observable transitions from the screenshots:

```text
Initial (empty prompt)
   → Field focused → Recent searches (if history exists)
   → Query typed → Suggestions + keyboard
         ├── Submit / suggestion tapped → Preview results
         │        └── See ... more tapped → Category results
         │                 └── Back → Preview results
         ├── Clear (X) → Empty field (recent/suggestions; exact state Unknown)
         └── Back → Previous screen

Suggestions / results → Overflow (…) → Refresh popup → tap Refresh → [Unknown]
```

Loading, empty-results, error, and refreshing transitions are **Unknown**
and must be verified against the official app before implementation.

------------------------------------------------------------------------

## 6. Acceptance Criteria & Open Questions

### 6.1 Acceptance Criteria

**UI**

- [ ] Search screen app bar shows back arrow, query field with
  `Search GitHub` placeholder, and overflow (`...`) action; a clear (`X`)
  icon appears inside the field when a query is present.
- [ ] Empty state matches `search.png`: centered `Find your stuff.`
  headline and exact description text on a light gray background.
- [ ] Focused empty field shows the `Recent searches` header, `CLEAR`
  action, and recent query rows with the diagonal arrow icon.
- [ ] Typing shows all seven suggestion rows in the documented order with
  matching icons and exact labels, plus the qualifier chip row above the
  keyboard when the keyboard is open.
- [ ] Overflow menu shows the `Refresh` item in an anchored popup.
- [ ] Preview results render category sections with headers, item rows
  matching the documented fields, and exact `See ... more` rows.
- [ ] Category screens render a back arrow with the category title and the
  same item template as preview sections.
- [ ] Bottom navigation remains visible with **Home** selected across all
  Search states.
- [ ] Light-theme colors, typography hierarchy, spacing, dividers, pills,
  and rounded shapes match the reference screenshots.
- [ ] Dark-theme colors match equivalent elements and states on other
  dark-theme screens.

**Interaction**

- [ ] Tapping back leaves Search and returns to the previous screen.
- [ ] Typing updates suggestions dynamically using the typed query.
- [ ] Tapping `X` clears the query.
- [ ] Tapping a recent row, suggestion, or `Jump to` produces its
  documented result.
- [ ] Tapping `See ... more` opens the corresponding category screen, and
  back returns to preview results.
- [ ] Tapping a result opens its detail screen and back returns to Search.
- [ ] Overflow `Refresh` produces the documented refresh behavior.

**States**

- [ ] Initial, focused/recent, suggestions, preview results, and category
  results states match the screenshots.
- [ ] Loading, empty-results, error, and refreshing states match the
  confirmed answers to the Open Questions.

### 6.2 Open Questions

| Item | Description | Status |
| ---- | ----------- | ------ |
| Dark theme | Verify inferred colors against a Search screenshot in dark mode when available. | Open |
| Loading state | Appearance while a search is running (inline spinner, skeleton, overlay, or none). | Open |
| Empty results | Copy, illustration/icon, and layout when a query returns no results. | Open |
| Error state | Copy, retry affordance, and layout when search fails or is offline. | Open |
| Refresh action | What `Refresh` actually reloads (results, recents, or suggestions) and its visible feedback. | Open |
| Clear (`X`) behavior | Whether clearing returns to recent searches, suggestions, or the empty prompt. | Open |
| Recent searches | Maximum number of entries, ordering, per-row removal, and `CLEAR` confirmation. | Open |
| Recent row tap | Whether it runs the search immediately or only fills the field. | Open |
| Keyboard-dismissed suggestions | Whether suggestions remain visible after manually dismissing the keyboard (only the overflow-open case is observed). | Open |
| Qualifier chips | Source of the chips (`repo`, `user`, `org`, `path`, clipped fifth chip), scroll behavior, and tap effect. | Open |
| `Jump to` | Target behavior of the `Jump to "query"` suggestion. | Open |
| Suggestion scope behavior | Whether tapping e.g. `Repositories with "query"` filters preview results to that category or only orders-scrolls to that section. | Open |
| Section ordering | Exact order of result sections in preview results; observed adjacencies are Repositories→Issues, Issues→Pull Requests, Pull Requests→People, People→Organizations, with Code shown as its own section. | Open |
| Section thresholds | How many items are shown per preview section before the `See ... more` row appears. | Open |
| Count formatting | Rules for result counts (`8.8k`, `23k`, `19k`, or raw numbers like `21`). | Open |
| Category screen pagination | Whether `S02` lists load more on scroll, and whether filters/sorts exist. | Open |
| Category list count | Whether `S02` shows the total count or header metadata. | Open |
| Query preservation | Whether back from category or detail screens restores query, results, and scroll position. | Open |
| Code result thresholds | Whether `See more code results` has a numeric variant or always omits the count; number of code results shown. | Open |
| Search history trigger | Whether recent searches are recorded on submit, suggestion tap, or both. | Open |
| Bottom navigation during Search | Whether tapping another tab from Search discards the query or preserves Search state. | Open |

### Documentation Notes

- **Observed:** All screen layouts, labels, controls, suggestion rows,
  result row fields, `See ... more` rows, category titles, overflow
  `Refresh` item, and visual styling are confirmed by the 17 screenshots
  under `docs/design/references/screenshots/search/`.
- **Inferred:** Navigation outcomes (back, result tap, suggestion tap,
  `See ... more` navigation, recent row tap, clear behavior, qualifier
  chips, keyboard back handling) are reasonable interpretations not
  verified hands-on.
- **Unknown:** Loading, empty-results, error, refreshing, and exact dark-theme
  colors; history limits and persistence; query/scroll restoration;
  section thresholds and ordering; pagination; and tab-switch behavior.
- This specification is framework-independent and intentionally omits
  Flutter, Jetpack Compose, SwiftUI, and React Native implementation
  details.
