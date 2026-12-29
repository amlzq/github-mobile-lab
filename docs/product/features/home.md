# Home

## 1. Overview

### 1.1 Description

The Home tab is the default landing screen of the app shell and the first
tab in the bottom navigation bar. It provides quick entry points to the
signed-in user's work, favorite repositories, and configurable
shortcuts, together with global actions in the top app bar (search,
refresh, create, and account avatar).

### 1.2 Scope

**Included**

- Home screen (`S01`) with top app bar, scrollable content, and the
  selected Home tab in the bottom navigation bar.
- Global app bar actions: search, refresh, create (`+`), and account
  avatar.
- **My Work** section: seven navigation rows and its overflow (`...`)
  action.
- **Favorites** section: empty state with description and
  `ADD FAVORITES` button.
- **Shortcuts** section: empty state with icon cluster, marketing copy,
  and `GET STARTED` button.

**Excluded**

- Destination screens opened from My Work rows (Issues, Pull Requests,
  Discussions, Projects, Top Repositories, Organizations, Starred).
- The Search screen and its flows.
- The Inbox, Explore, and Copilot tabs, and the bottom navigation bar
  behavior itself (covered by the App Shell specification).
- The Add Favorites flow, the Shortcuts setup flow, the create menu, the
  My Work overflow menu, and account/profile navigation.

------------------------------------------------------------------------

## 2. Information Architecture

### 2.1 Screen Inventory

| Screen ID | Screen Name | Description |
| --------- | ----------- | ----------- |
| S01 | Home | Default tab. Pinned top app bar above a vertically scrollable list containing the My Work, Favorites, and Shortcuts sections; fixed bottom navigation bar with Home selected. |

### 2.2 Screen Hierarchy

```text
Home
└── S01 Home
    ├── My Work rows → destination lists (out of scope)
    ├── Favorites → Add Favorites flow (out of scope)
    ├── Shortcuts → Shortcuts setup flow (out of scope)
    └── App bar actions → Search / Create / Account (out of scope)
```

------------------------------------------------------------------------

## 3. User Flows

### 3.1 Browse Home Content

**Goal:** Review work entry points, favorites, and shortcuts on the Home
tab.

**Steps:**

1. App opens on the Home tab with **Home** selected in the bottom
   navigation bar (Observed).
2. The user sees the top app bar and the **My Work** section filling the
   first viewport; **Shortcuts** is partially visible at the bottom
   (Observed, `home.png`).
3. The user scrolls the content upward; the top app bar stays pinned
   while the sections scroll beneath it (Observed, `home2.png`).
4. The full **Favorites** and **Shortcuts** sections are revealed (Observed,
   `home2.png`). When the content ends above the bottom navigation bar, the
   uncovered area shows a black background (Observed, `home2.png`).

**Navigation:**

- Entry: App launch / default tab; bottom navigation **Home** item.
- Exit: Tapping another bottom navigation tab, or an action / row that
  opens another screen.
- Back behavior: The Home tab is the root destination; system back is
  expected to exit the app rather than navigate within Home (Inferred).

### 3.2 Open a My Work Destination

**Goal:** Navigate to one of the user's work lists.

**Steps:**

1. The user taps a row in **My Work**: Issues, Pull Requests,
   Discussions, Projects, Top Repositories, Organizations, or Starred
   (Observed as tappable-style list rows).
2. The app opens the corresponding destination screen for the selected
   category (Inferred; destination screens are out of scope).

**Navigation:**

- Entry: `S01` Home → My Work row.
- Exit: System back / navigation gesture returns to Home (Inferred).
- Back behavior: Returns to Home with the previous scroll position
  preserved (Unknown).

### 3.3 Open Search from Home

**Goal:** Start a search from the Home app bar.

**Steps:**

1. The user taps the magnifying-glass action in the top app bar
   (Observed).
2. The Search screen opens (Inferred from the App Shell / Search scope).

**Navigation:**

- Entry: `S01` Home → app bar search icon.
- Exit / Back behavior: Returns to Home (Inferred).

### 3.4 Switch Tabs from Home

**Goal:** Move to another primary section of the app.

**Steps:**

1. The user taps **Inbox**, **Explore**, or **Copilot** in the bottom
   navigation bar (Observed as available destinations).
2. The app switches to the selected tab (Inferred; owned by App Shell).
3. Tapping the already-selected **Home** item while on Home scrolls the
   content back to the top / resets to root (Unknown; App Shell
   convention).

**Navigation:**

- Entry: Bottom navigation bar.
- Exit: Tapping **Home** returns to `S01`.
- Back behavior: Tab switching does not stack history in the standard
  bottom-navigation model (Inferred).

------------------------------------------------------------------------

## 4. Screen Specifications

### 4.1 Home

**Screen ID:** S01

**Screenshot References:**

- `../../design/references/screenshots/home/home.png` — top of page;
  My Work fully visible, Shortcuts header just visible above the bottom
  navigation bar.
- `../../design/references/screenshots/home/home2.png` — scrolled state;
  Organizations/Starred, full Favorites empty state, and full Shortcuts
  empty state visible.

> Screenshots are captured on Android in dark theme at 1080 × 2400 px.

#### Layout Structure

Top to bottom:

1. **System status bar** — time and system indicators (device chrome).
2. **Top app bar** (pinned):
   - Left: screen title **Home**.
   - Right: four horizontally arranged actions — search (magnifier),
     refresh (two circular arrows), create (plus inside a circle), and a
     circular account avatar.
3. **Scrollable content area** (background `#17181C`):
   - **My Work** section:
     - Header row: section title **My Work** on the left and a horizontal
       three-dot overflow action on the right.
     - Seven full-width navigation rows stacked vertically, each with a
       rounded-square colored icon tile on the left and a text label.
   - Full-width hairline divider.
   - **Favorites** section:
     - Section title **Favorites**.
     - Empty state: centered two-line description, then a full-width
       outlined button labeled **ADD FAVORITES**.
   - Full-width hairline divider.
   - **Shortcuts** section:
     - Section title **Shortcuts**.
     - Empty state: centered row of eight overlapping circular icons, a
       bold headline, a two-line description, then a full-width outlined
       button labeled **GET STARTED**.
4. **Bottom navigation bar** (fixed):
   - Top hairline divider.
   - Four equally spaced items: **Home** (selected), **Inbox**,
     **Explore**, **Copilot**, each with an icon above its label.
   - System gesture bar at the bottom (device chrome).

#### UI Components

| Component | Content | Description |
| --------- | ------- | ----------- |
| App bar title | `Home` | Large, bold, left-aligned screen title. |
| Search action | Magnifier icon | Opens Search (Inferred). Light-blue tinted icon. |
| Refresh action | Circular-arrows icon | Refreshes Home content; visible loading feedback is Unknown. Light-blue tinted icon. |
| Create action | Plus inside a circle | Opens a create menu / sheet; contents Unknown. Light-blue tinted icon. |
| Account avatar | Circular pixel/identicon avatar with purple-and-white pattern | Opens account/profile menu; contents Unknown. |
| My Work header | `My Work` | Section title, left-aligned; paired with the overflow action. |
| My Work overflow | Horizontal three-dot icon (`...`) | Opens section options menu; contents Unknown. Muted gray icon. |
| My Work row — Issues | `Issues` | Green tile with open-issue (circle-dot) icon. |
| My Work row — Pull Requests | `Pull Requests` | Blue tile with pull-request (branch/merge) icon. |
| My Work row — Discussions | `Discussions` | Purple tile with speech-bubble icon. |
| My Work row — Projects | `Projects` | Medium-gray tile with table/grid icon. |
| My Work row — Top Repositories | `Top Repositories` | Dark-gray tile with repository icon. |
| My Work row — Organizations | `Organizations` | Orange tile with building icon. |
| My Work row — Starred | `Starred` | Yellow tile with outline star icon. |
| Section divider | — | Full-width hairline separating My Work / Favorites / Shortcuts. |
| Favorites header | `Favorites` | Section title, left-aligned. |
| Favorites empty description | `Add favorite repositories for quick access at any time, without having to search` | Centered, muted gray, two lines. |
| Favorites action button | `ADD FAVORITES` | Full-width outlined button with uppercase blue label; opens Add Favorites flow (Inferred). |
| Shortcuts header | `Shortcuts` | Section title, left-aligned. |
| Shortcuts icon cluster | 8 circular icons: lightning (gray), issue (green), pull request (blue), discussion (purple), organization (orange), people (pink), projects/briefcase (purple), repository/code (gray) | Centered, slightly overlapping row illustrating available shortcuts. |
| Shortcuts headline | `The things you need, one tap away` | Centered, bold white text. |
| Shortcuts empty description | `Fast access your lists of Issues, Pull Requests, or Discussions` | Centered, muted gray, two lines. |
| Shortcuts action button | `GET STARTED` | Full-width outlined button with uppercase blue label; opens Shortcuts setup flow (Inferred). |
| Bottom nav — Home | `Home` | Selected state: light-blue filled home icon inside a rounded blue-tinted pill; white label. |
| Bottom nav — Inbox | `Inbox` | Inactive: gray inbox tray icon and gray label. |
| Bottom nav — Explore | `Explore` | Inactive: gray telescope icon and gray label. |
| Bottom nav — Copilot | `Copilot` | Inactive: gray Copilot head icon and gray label. |

#### Visual Characteristics

- **Theme:** Both themes are required. The screenshots show only the
  dark theme. Infer light-theme colors from other light-theme screens
  following the [design guidelines](../../design/design-guidelines.md#light-and-dark-themes).
- **Backgrounds:** Content background `#17181C`; bottom navigation bar
  shares the dark surface with a subtle top hairline (`#25262A`
  approx.); when scrolled content ends above the navigation bar, the
  uncovered page background is black (`#050505` approx., Observed in
  `home2.png`).
- **Layout & alignment:**
  - App bar title left-aligned; actions right-aligned with even spacing.
  - Section headers left-aligned with the same leading inset as content
    (approx. 43 px / ~14 dp at 1080 px width, Observed).
  - My Work rows span the full width; icon tile left edge aligns with
    the section header, label follows to the right with a fixed gap.
  - Favorites and Shortcuts empty states are horizontally centered within
    the content width; buttons stretch across the content width with
    equal side margins.
- **Spacing & sizing (approx. from 1080 px-wide screenshots):**
  - Icon tiles are rounded squares roughly 84 px (≈28 dp at 3x) per side
    with small corner radii.
  - My Work rows have a uniform vertical pitch of roughly 148 px (≈49 dp),
    with generous vertical padding and no row dividers.
  - Section dividers are 1 px hairlines spanning the full screen width.
  - Outlined buttons are roughly 115 px tall (≈38 dp) with rounded
    corners and a ~1 px border.
  - Bottom navigation is a fixed-height bar with four equal-width items.
- **Typography:**
  - Screen title **Home**: large, bold, white.
  - Section headers (**My Work**, **Favorites**, **Shortcuts**):
    medium-large, semibold, white.
  - My Work row labels: regular weight, white, larger body size.
  - Empty-state descriptions: regular, muted gray (approx. `#9DA0A6`),
    centered, two lines.
  - Shortcuts headline: bold, white, centered.
  - Button labels: uppercase, semibold, accent blue, letter-spaced.
  - Bottom navigation labels: small, regular; selected label white,
    inactive labels muted gray.
- **Colors:**
  - Surface/background: `#17181C`.
  - Divider hairline: `#323337`.
  - Outlined button: fill `#1F1F24`, border `#3A3A3F`.
  - Accent blue (icons, button labels, selected nav): approx. `#85BEFF`.
  - Selected nav pill background: approx. `#1A2B40`.
  - Icon tile colors (Observed): Issues `#40D663`; Pull Requests
    `#2E8FFF`; Discussions `#7548C7`; Projects `#9194A1`; Top
    Repositories `#41434E`; Organizations `#FF8A38`; Starred `#FFCB1A`.
  - Tile glyphs are white line icons.
- **Icons & images:** Monochrome line icons are used for app bar actions,
  My Work row tiles, Shortcuts cluster, and bottom navigation. The
  account avatar is the only photographic/generated image element.
- **Borders, dividers, shapes:** Rounded-square tiles, fully rounded
  (circular) avatar and Shortcuts icons, rounded outlined buttons,
  pill-shaped selected bottom-nav indicator.

#### Data Display

| Field | Description | Example |
| ----- | ----------- | ------- |
| App bar title | Static screen name | `Home` |
| My Work rows | Fixed list of the user's work categories | `Issues`, `Pull Requests`, `Discussions`, `Projects`, `Top Repositories`, `Organizations`, `Starred` |
| Favorites empty copy | Shown when no favorite repositories are configured | `Add favorite repositories for quick access at any time, without having to search` |
| Favorites call to action | Button label | `ADD FAVORITES` |
| Shortcuts empty headline | Marketing headline when no shortcuts exist | `The things you need, one tap away` |
| Shortcuts empty copy | Supporting description | `Fast access your lists of Issues, Pull Requests, or Discussions` |
| Shortcuts call to action | Button label | `GET STARTED` |
| Bottom navigation labels | Primary destinations | `Home`, `Inbox`, `Explore`, `Copilot` |

------------------------------------------------------------------------

## 5. Interaction & UI States

### 5.1 Interactions

| Component | Trigger | App Behavior | Result |
| --------- | ------- | ------------ | ------ |
| Search action | Tap | Opens Search screen (Inferred) | Search UI appears (Inferred) |
| Refresh action | Tap | Refreshes Home content (Inferred) | Updated content; loading indicator Unknown |
| Create action | Tap | Opens create menu or sheet (Inferred) | Contents Unknown |
| Account avatar | Tap | Opens account/profile entry (Inferred) | Contents Unknown |
| My Work overflow (`...`) | Tap | Opens section options menu (Inferred) | Contents Unknown |
| My Work row | Tap | Navigates to the corresponding work list (Inferred) | Destination screen appears (out of scope) |
| My Work row | Long press | No documented behavior | Unknown |
| `ADD FAVORITES` button | Tap | Opens Add Favorites flow (Inferred) | Flow UI appears (Unknown) |
| `GET STARTED` button | Tap | Opens Shortcuts setup flow (Inferred) | Flow UI appears (Unknown) |
| Content area | Vertical scroll | Top app bar stays pinned; sections scroll beneath it (Observed) | Lower sections revealed; app bar and bottom nav remain fixed |
| Content area | Pull down at top | Refresh gesture | Unknown; no refresh indicator shown in screenshots |
| Bottom navigation item (inactive) | Tap | Switches to that tab (Inferred; App Shell) | Selected tab shown |
| Bottom navigation item (Home, already selected) | Tap | Expected to scroll to top / reset root (Unknown) | — |

### 5.2 UI States

| State | Description | Expected UI |
| ----- | ----------- | ----------- |
| Initial | Before content is available | Unknown; no initial/launch screenshot available |
| Loading | Content is being loaded | Unknown; no loading treatment visible |
| Content | Sections are available | My Work list with all seven rows; Favorites and Shortcuts render either empty or populated states. Empty states are Observed; populated states are Unknown. |
| Empty (Favorites) | No favorite repositories configured | Centered description + `ADD FAVORITES` outlined button (Observed) |
| Empty (Shortcuts) | No shortcuts configured | Icon cluster + headline + description + `GET STARTED` outlined button (Observed) |
| Error | A refresh or load operation failed | Unknown |
| Refreshing | Content is being refreshed after the refresh action | Unknown |

### 5.3 State Transitions

Only the observed content states can be stated with confidence:

```text
[Initial / Loading: Unknown] → Content (My Work + Favorites + Shortcuts)

Favorites:  Empty (Observed) ⇄ Populated (Unknown; after Add Favorites flow)
Shortcuts:  Empty (Observed) ⇄ Populated (Unknown; after Shortcuts setup flow)
```

Refreshing and error transitions are **Unknown** and should be confirmed
against the official app before implementation.

------------------------------------------------------------------------

## 6. Acceptance Criteria & Open Questions

### 6.1 Acceptance Criteria

**UI**

- [ ] Home is the default tab and shows **Home** selected in the bottom
  navigation bar.
- [ ] The pinned top app bar shows the title `Home` and, from left to
  right, search, refresh, create, and avatar actions.
- [ ] The scrollable content renders, in order: My Work, divider,
  Favorites, divider, Shortcuts.
- [ ] My Work shows the header with overflow action and all seven rows
  with matching labels, order, tile colors, and glyph icons.
- [ ] The Favorites empty state shows the exact description and
  `ADD FAVORITES` button.
- [ ] The Shortcuts empty state shows the eight-icon cluster, exact
  headline, exact description, and `GET STARTED` button.
- [ ] Dark-theme colors, typography hierarchy, spacing, dividers, and
  rounded shapes match the specification and reference screenshots.
- [ ] Light-theme colors match equivalent elements and states on other
  light-theme screens.
- [ ] Scrolling keeps the app bar and bottom navigation fixed and moves
  content beneath them; uncovered area below short content is black.

**Interaction**

- [ ] Tapping the search action opens the Search screen.
- [ ] Tapping a My Work row opens its destination, and back returns to
  Home.
- [ ] Tapping `ADD FAVORITES` and `GET STARTED` opens their respective
  flows (once those flows are specified).
- [ ] Tapping inactive bottom navigation items switches tabs; tapping
  Home returns to Home.
- [ ] Refresh, create, avatar, and overflow actions produce the documented
  product behavior once confirmed.

**States**

- [ ] Empty Favorites and empty Shortcuts states render as shown in the
  reference screenshots.
- [ ] Loading, refreshing, populated, and error states are implemented per
  the confirmed answers to the Open Questions below.

### 6.2 Open Questions

| Item | Description | Status |
| ---- | ----------- | ------ |
| Refresh action | Whether tapping refresh shows a spinner, inline indicator, or silent reload; whether it triggers haptics or a toast. | Open |
| Create action | Contents and layout of the menu/sheet opened by `+`. | Open |
| Account avatar | Destination and menu contents. | Open |
| My Work overflow | Contents of the `...` menu and whether rows can be reordered or hidden. | Open |
| Add Favorites flow | Screen/sheet contents, search behavior, and resulting populated Favorites layout. | Open |
| Shortcuts setup flow | Screens, available shortcut types, limits, and resulting populated Shortcuts layout. | Open |
| Populated Favorites | Layout, item content, and ordering when favorites exist. | Open |
| Populated Shortcuts | Layout, item content, and editing behavior when shortcuts exist. | Open |
| My Work row destinations | Which exact screens each row opens and their behaviors. | Open |
| Loading / error / offline | Appearance and behavior during initial load, refresh failure, and offline states. | Open |
| Pull-to-refresh | Whether the content supports pull-to-refresh and its indicator style. | Open |
| Light theme | Verify inferred colors against a Home screenshot in light mode when available. | Open |
| Status bar / insets | Edge-to-edge behavior and status-bar icon tinting across platforms. | Open |
| Scroll restoration | Whether returning from a destination restores the previous scroll offset. | Open |
| Re-tap Home tab | Whether tapping the active Home tab scrolls content to top. | Open |

### Documentation Notes

- **Observed:** Screen structure, labels, icons, colors, spacing, scroll
  behavior, empty states, and the selected bottom navigation item are
  confirmed by `home.png` and `home2.png`.
- **Inferred:** Navigation outcomes for app bar actions, My Work rows,
  empty-state buttons, and bottom navigation tab switching are reasonable
  interpretations based on established app patterns and the feature
  template; they have not been verified hands-on.
- **Unknown:** Initial/loading/error/refreshing states, populated
  Favorites/Shortcuts layouts, menus and flows beyond their entry points,
  exact light-theme colors, and gesture behavior are not evidenced by the available
  screenshots.
- This specification is framework-independent and intentionally omits
  Flutter, Jetpack Compose, SwiftUI, and React Native implementation
  details.
