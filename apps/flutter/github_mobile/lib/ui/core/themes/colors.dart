import 'dart:ui';

/// GitHub dark palette shared by the app's screens.
///
/// Values are sampled from the reference screenshots under
/// `docs/design/references/screenshots`. Light-theme values are not
/// specified yet; screens fall back to the Material color scheme.
abstract final class AppColors {
  /// Primary dark surface (app bar, content, bottom navigation bar).
  static const Color surface = Color(0xFF17181C);

  /// Page background revealed below short scrollable content.
  static const Color pageBackground = Color(0xFF050505);

  /// Primary text color.
  static const Color textPrimary = Color(0xFFFBFBFC);

  /// Secondary text (empty-state descriptions).
  static const Color textMuted = Color(0xFFBFC1C9);

  /// Tertiary text and inactive icons (overflow menu, inactive nav icons).
  static const Color textFaint = Color(0xFF6C6F7E);

  /// Inactive bottom navigation label.
  static const Color textLabelInactive = Color(0xFF9E9EA1);

  /// Accent blue (app bar actions, button labels, selected navigation).
  static const Color accent = Color(0xFF85BEFF);

  /// Section divider hairline.
  static const Color divider = Color(0xFF323337);

  /// Outlined button fill and border.
  static const Color buttonFill = Color(0xFF1F1F24);
  static const Color buttonBorder = Color(0xFF3A3A3F);

  /// Selected bottom navigation indicator (pill) background.
  static const Color navIndicator = Color(0xFF1A2B40);
}
