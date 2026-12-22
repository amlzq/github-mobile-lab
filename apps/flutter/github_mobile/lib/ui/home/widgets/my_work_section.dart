import 'package:flutter/material.dart';

import '../../core/themes/colors.dart';
import '../view_models/home_viewmodel.dart';
import 'home_section.dart';
import 'work_item_glyph.dart';

/// Icon tile and row metrics measured from the reference screenshots.
const double _tileSize = 28;
const double _tileRadius = 4;
const double _rowHeight = 49;
const double _labelGap = 14;

/// **My Work** section: header with overflow action and the fixed list of
/// navigation rows.
class MyWorkSection extends StatelessWidget {
  const MyWorkSection({
    super.key,
    required this.items,
    this.onItemTap,
    this.onOverflowTap,
  });

  final List<MyWorkItem> items;
  final ValueChanged<MyWorkItem>? onItemTap;
  final VoidCallback? onOverflowTap;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        HomeSectionHeader(
          title: 'My Work',
          trailing: Padding(
            padding: const EdgeInsets.only(right: 4),
            child: IconButton(
              icon: const Icon(Icons.more_horiz, size: 18),
              color: AppColors.textFaint,
              tooltip: 'More options',
              padding: EdgeInsets.zero,
              constraints: const BoxConstraints.tightFor(width: 40, height: 40),
              style: IconButton.styleFrom(
                tapTargetSize: MaterialTapTargetSize.shrinkWrap,
              ),
              onPressed: onOverflowTap,
            ),
          ),
        ),
        for (final item in items)
          MyWorkRow(
            item: item,
            onTap: onItemTap == null ? null : () => onItemTap!(item),
          ),
      ],
    );
  }
}

/// One navigation row: colored icon tile followed by its label.
class MyWorkRow extends StatelessWidget {
  const MyWorkRow({super.key, required this.item, this.onTap});

  final MyWorkItem item;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      child: SizedBox(
        height: _rowHeight,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: kHomeInset),
          child: Row(
            children: [
              Container(
                width: _tileSize,
                height: _tileSize,
                decoration: BoxDecoration(
                  color: item.tileColor,
                  borderRadius: BorderRadius.circular(_tileRadius),
                ),
                alignment: Alignment.center,
                child: WorkItemGlyph(item: item),
              ),
              const SizedBox(width: _labelGap),
              Expanded(
                child: Text(
                  item.label,
                  style: TextStyle(
                    fontSize: 14,
                    color: Theme.of(context).colorScheme.onSurface,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
