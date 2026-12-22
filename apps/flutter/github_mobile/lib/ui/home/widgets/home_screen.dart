import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

import '../../../routing/routes.dart';
import '../../core/themes/colors.dart';
import '../view_models/home_viewmodel.dart';
import 'favorites_section.dart';
import 'home_section.dart';
import 'my_work_section.dart';
import 'shortcuts_section.dart';
import 'work_item_glyph.dart';

/// Home tab (HOME.md `S01`): pinned app bar above the My Work, Favorites
/// and Shortcuts sections.
///
/// The app bar exposes search, refresh, create and the account avatar.
/// Beyond search, the destinations and behaviors of these actions and of
/// the section entry points are unspecified (HOME.md §6.2), so they are
/// wired as no-ops for now.
class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key, this.viewModel = const HomeViewModel()});

  final HomeViewModel viewModel;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;
    // Below short content the reference shows a black page background in
    // dark mode; light mode is unspecified and uses the default surface.
    final pageBackground = theme.brightness == Brightness.dark
        ? AppColors.pageBackground
        : colorScheme.surface;

    return Scaffold(
      backgroundColor: pageBackground,
      appBar: AppBar(
        titleSpacing: kHomeInset,
        title: Text(
          'Home',
          style: TextStyle(
            fontSize: 18,
            fontWeight: FontWeight.w700,
            color: colorScheme.onSurface,
          ),
        ),
        backgroundColor: colorScheme.surface,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        scrolledUnderElevation: 0,
        actions: [
          _AppBarAction(
            icon: Icons.search,
            tooltip: 'Search',
            onPressed: () => context.push(Routes.search),
          ),
          // TODO(home): confirm refresh feedback (HOME.md §6.2).
          _AppBarAction(
            icon: Icons.refresh,
            tooltip: 'Refresh',
            onPressed: () {},
          ),
          // TODO(home): open the create menu once specified.
          _AppBarAction(
            icon: Icons.add_circle_outline,
            tooltip: 'Create',
            onPressed: () {},
          ),
          // TODO(home): open the account menu once specified.
          Padding(
            padding: const EdgeInsets.only(right: 2),
            child: IconButton(
              tooltip: 'Account',
              padding: EdgeInsets.zero,
              constraints: const BoxConstraints.tightFor(width: 42, height: 42),
              style: IconButton.styleFrom(
                tapTargetSize: MaterialTapTargetSize.shrinkWrap,
              ),
              onPressed: () {},
              icon: const IdenticonAvatar(),
            ),
          ),
        ],
      ),
      // The list itself is transparent, so the black page background
      // shows below the content once it ends (HOME.md §3.1).
      body: ListView(
        padding: EdgeInsets.zero,
        children: [
          ColoredBox(
            color: colorScheme.surface,
            child: Column(
              children: [
                MyWorkSection(
                  items: viewModel.myWorkItems,
                  // TODO(home): navigate to the row destination once specified.
                  onItemTap: (_) {},
                  onOverflowTap: () {},
                ),
                const SizedBox(height: 10),
                const HomeSectionDivider(),
                // TODO(home): open the Add Favorites flow once specified.
                const FavoritesSection(onAddFavorites: _noop),
                const SizedBox(height: 42),
                const HomeSectionDivider(),
                // TODO(home): open the Shortcuts setup flow once specified.
                const ShortcutsSection(onGetStarted: _noop),
                const SizedBox(height: 22),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

/// 42×42 app bar action with a 20dp accent-tinted icon, matching the
/// spacing of the reference app bar.
class _AppBarAction extends StatelessWidget {
  const _AppBarAction({
    required this.icon,
    required this.tooltip,
    required this.onPressed,
  });

  final IconData icon;
  final String tooltip;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return IconButton(
      icon: Icon(icon, size: 20),
      tooltip: tooltip,
      color: AppColors.accent,
      padding: EdgeInsets.zero,
      constraints: const BoxConstraints.tightFor(width: 42, height: 42),
      style: IconButton.styleFrom(
        tapTargetSize: MaterialTapTargetSize.shrinkWrap,
        foregroundColor: AppColors.accent,
      ),
      onPressed: onPressed,
    );
  }
}

/// Placeholder handler for entry points whose flow is not specified yet.
void _noop() {}
