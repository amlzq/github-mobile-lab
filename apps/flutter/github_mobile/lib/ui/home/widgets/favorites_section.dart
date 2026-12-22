import 'package:flutter/material.dart';

import 'home_section.dart';

/// **Favorites** section.
///
/// Only the empty state is specified (HOME.md §5.2); the populated list
/// layout is an open question.
class FavoritesSection extends StatelessWidget {
  const FavoritesSection({super.key, required this.onAddFavorites});

  /// Called when `ADD FAVORITES` is tapped.
  final VoidCallback onAddFavorites;

  static const _emptyDescription =
      'Add favorite repositories for quick access at any time, without '
      'having to search';

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        const HomeSectionHeader(title: 'Favorites'),
        const SizedBox(height: 13),
        const HomeSectionDescription(text: _emptyDescription),
        const SizedBox(height: 12),
        HomeSectionButton(label: 'ADD FAVORITES', onPressed: onAddFavorites),
      ],
    );
  }
}
