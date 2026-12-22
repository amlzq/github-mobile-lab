import 'package:flutter/material.dart';

import '../../core/themes/colors.dart';

/// Horizontal inset shared by section headers, rows and buttons.
const double kHomeInset = 14;

/// Section title row (e.g. `My Work`, `Favorites`, `Shortcuts`).
class HomeSectionHeader extends StatelessWidget {
  const HomeSectionHeader({super.key, required this.title, this.trailing});

  final String title;

  /// Optional action placed at the trailing edge (e.g. the My Work
  /// overflow menu).
  final Widget? trailing;

  @override
  Widget build(BuildContext context) {
    final textColor = Theme.of(context).colorScheme.onSurface;

    return SizedBox(
      height: 52,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: kHomeInset),
        child: Row(
          children: [
            Expanded(
              child: Text(
                title,
                style: TextStyle(
                  fontSize: 14,
                  fontWeight: FontWeight.w600,
                  color: textColor,
                ),
              ),
            ),
            ?trailing,
          ],
        ),
      ),
    );
  }
}

/// Full-width 1-physical-pixel hairline between sections.
class HomeSectionDivider extends StatelessWidget {
  const HomeSectionDivider({super.key});

  @override
  Widget build(BuildContext context) {
    final thickness = 1 / MediaQuery.devicePixelRatioOf(context);

    return SizedBox(
      height: thickness,
      child: ColoredBox(color: AppColors.divider),
    );
  }
}

/// Full-width outlined call-to-action button (`ADD FAVORITES`,
/// `GET STARTED`).
class HomeSectionButton extends StatelessWidget {
  const HomeSectionButton({
    super.key,
    required this.label,
    required this.onPressed,
  });

  final String label;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: kHomeInset),
      child: OutlinedButton(
        onPressed: onPressed,
        style: ButtonStyle(
          minimumSize: WidgetStateProperty.all(const Size.fromHeight(38)),
          padding: WidgetStateProperty.all(
            const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
          ),
          tapTargetSize: MaterialTapTargetSize.shrinkWrap,
          backgroundColor: WidgetStateProperty.all(AppColors.buttonFill),
          foregroundColor: WidgetStateProperty.all(AppColors.accent),
          side: WidgetStateProperty.all(
            const BorderSide(color: AppColors.buttonBorder),
          ),
          shape: WidgetStateProperty.all(
            RoundedRectangleBorder(borderRadius: BorderRadius.circular(6)),
          ),
          textStyle: WidgetStateProperty.all(
            Theme.of(context).textTheme.labelLarge!.copyWith(
              fontSize: 12,
              fontWeight: FontWeight.w600,
              letterSpacing: 1.2,
            ),
          ),
        ),
        child: Text(label),
      ),
    );
  }
}

/// Centered secondary description used by the empty states.
class HomeSectionDescription extends StatelessWidget {
  const HomeSectionDescription({super.key, required this.text});

  final String text;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: kHomeInset),
      child: Text(
        text,
        textAlign: TextAlign.center,
        style: TextStyle(
          fontSize: 14,
          height: 19 / 14,
          color: Theme.of(context).colorScheme.onSurfaceVariant,
        ),
      ),
    );
  }
}
