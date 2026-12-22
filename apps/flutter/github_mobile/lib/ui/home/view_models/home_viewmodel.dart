import 'dart:ui';

import 'package:flutter/material.dart';

/// Destinations listed in the **My Work** section of Home, in display
/// order (HOME.md §4.1).
enum MyWorkItem {
  issues('Issues', Color(0xFF40D663)),
  pullRequests('Pull Requests', Color(0xFF2E8FFF)),
  discussions('Discussions', Color(0xFF7548C7)),
  projects('Projects', Color(0xFF9194A1)),
  topRepositories('Top Repositories', Color(0xFF41434E)),
  organizations('Organizations', Color(0xFFFF8A38)),
  starred('Starred', Color(0xFFFFCB1A));

  const MyWorkItem(this.label, this.tileColor);

  /// Row label.
  final String label;

  /// Background color of the leading rounded-square icon tile.
  final Color tileColor;
}

/// Presentation model of the Home tab.
///
/// Home has no remote data yet: the My Work list is fixed and the
/// Favorites / Shortcuts sections only specify an empty state. Loading,
/// error and populated states are open questions (HOME.md §6.2) and are
/// therefore not modelled.
class HomeViewModel {
  const HomeViewModel();

  /// Rows of the My Work section, in display order.
  List<MyWorkItem> get myWorkItems => MyWorkItem.values;
}
