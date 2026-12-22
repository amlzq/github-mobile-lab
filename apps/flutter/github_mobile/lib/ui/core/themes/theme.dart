import 'package:flutter/material.dart';

import 'colors.dart';

/// Application themes.
///
/// Seeded from GitHub's near-black brand color; Material 3 generates the
/// full light and dark color schemes. The dark scheme is then aligned with
/// the GitHub dark palette so screens match the reference screenshots.
abstract final class AppTheme {
  static const Color _seedColor = Color(0xFF24292E);

  static ThemeData get light => ThemeData(
    useMaterial3: true,
    colorScheme: ColorScheme.fromSeed(seedColor: _seedColor),
  );

  static ThemeData get dark {
    final colorScheme =
        ColorScheme.fromSeed(
          seedColor: _seedColor,
          brightness: Brightness.dark,
        ).copyWith(
          surface: AppColors.surface,
          onSurface: AppColors.textPrimary,
          onSurfaceVariant: AppColors.textMuted,
          primary: AppColors.accent,
        );

    final theme = ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: AppColors.surface,
    );

    return theme.copyWith(
      navigationBarTheme: NavigationBarThemeData(
        backgroundColor: AppColors.surface,
        surfaceTintColor: Colors.transparent,
        indicatorColor: AppColors.navIndicator,
        iconTheme: WidgetStateProperty.resolveWith(
          (states) => IconThemeData(
            size: 24,
            color: states.contains(WidgetState.selected)
                ? AppColors.accent
                : AppColors.textFaint,
          ),
        ),
        labelTextStyle: WidgetStateProperty.resolveWith(
          (states) => theme.textTheme.labelMedium!.copyWith(
            fontSize: 11,
            color: states.contains(WidgetState.selected)
                ? AppColors.textPrimary
                : AppColors.textLabelInactive,
          ),
        ),
      ),
    );
  }
}
