import 'package:flutter/material.dart';

import '../../core/themes/colors.dart';
import '../view_models/home_viewmodel.dart';
import 'home_section.dart';
import 'work_item_glyph.dart';

/// **Shortcuts** section.
///
/// Only the empty state is specified (HOME.md §5.2); the populated
/// layout and the setup flow are open questions.
class ShortcutsSection extends StatelessWidget {
  const ShortcutsSection({super.key, required this.onGetStarted});

  final VoidCallback onGetStarted;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        const HomeSectionHeader(title: 'Shortcuts'),
        const SizedBox(height: 22),
        const _ShortcutIconCluster(),
        const SizedBox(height: 16),
        Text(
          'The things you need, one tap away',
          textAlign: TextAlign.center,
          style: TextStyle(
            fontSize: 14,
            fontWeight: FontWeight.w700,
            color: Theme.of(context).colorScheme.onSurface,
          ),
        ),
        const SizedBox(height: 16),
        const HomeSectionDescription(
          text:
              'Fast access your lists of Issues, Pull Requests, or '
              'Discussions',
        ),
        const SizedBox(height: 18),
        HomeSectionButton(label: 'GET STARTED', onPressed: onGetStarted),
      ],
    );
  }
}

/// Overlapping row of eight circular icons illustrating the available
/// shortcut types.
class _ShortcutIconCluster extends StatelessWidget {
  const _ShortcutIconCluster();

  static const double _diameter = 26;
  static const double _step = 27;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: _step * (_icons.length - 1) + _diameter,
      height: _diameter,
      child: Stack(
        children: [
          for (var i = 0; i < _icons.length; i++)
            Positioned(
              left: i * _step,
              child: _ClusterIcon(color: _icons[i].$1, child: _icons[i].$2),
            ),
        ],
      ),
    );
  }
}

class _ClusterIcon extends StatelessWidget {
  const _ClusterIcon({required this.color, required this.child});

  final Color color;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: _ShortcutIconCluster._diameter,
      height: _ShortcutIconCluster._diameter,
      decoration: BoxDecoration(color: color, shape: BoxShape.circle),
      alignment: Alignment.center,
      child: child,
    );
  }
}

/// Cluster entries in display order: lightning, issue, pull request,
/// discussion, organization, people, project/briefcase, repository.
final List<(Color, Widget)> _icons = [
  (
    const Color(0xFF2E2F37),
    const Icon(Icons.bolt, size: 14, color: AppColors.textPrimary),
  ),
  (
    const Color(0xFF184D25),
    const WorkItemGlyph(item: MyWorkItem.issues, size: 14),
  ),
  (
    const Color(0xFF082A52),
    const WorkItemGlyph(item: MyWorkItem.pullRequests, size: 14),
  ),
  (
    const Color(0xFF2E1757),
    const WorkItemGlyph(item: MyWorkItem.discussions, size: 14),
  ),
  (
    const Color(0xFFA84603),
    const WorkItemGlyph(item: MyWorkItem.organizations, size: 14),
  ),
  (
    const Color(0xFF702653),
    const Icon(Icons.people_outline, size: 14, color: AppColors.textPrimary),
  ),
  (
    const Color(0xFF2E1757),
    const Icon(Icons.work_outline, size: 14, color: AppColors.textPrimary),
  ),
  (
    const Color(0xFF2E2F37),
    const WorkItemGlyph(item: MyWorkItem.topRepositories, size: 14),
  ),
];
