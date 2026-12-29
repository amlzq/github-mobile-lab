# Design Guidelines

## References

- [GitHub Mobile screenshots](references/screenshots/) provide the layout, dimensions, spacing, typography, colors, and visible states for each screen. Account for display density when measuring screenshot pixels.
- [Feature specifications](../product/features/) define screen content, interactions, and navigation.
- [Primer](https://primer.style/) provides visual resources, including color tokens.
- [Octicons](https://primer.style/octicons/) provides GitHub icons. Match the icon, size, and filled or outlined variant shown in the screenshot. If no Octicon matches, use an existing platform or library icon. Draw a custom icon only if neither source has a suitable match.

## Light and Dark Themes

Every screen must support both light and dark themes on all platforms.

Use the screen's own screenshots for each available theme. If a theme is missing, keep the screen's layout and dimensions and infer colors from other GitHub Mobile screens in the target theme. Match equivalent elements in the same state, including backgrounds, surfaces, text, icons, dividers, and selected controls.

For example, use light-theme screens to infer Home's light colors and dark-theme screens to infer Search's dark colors. Mark inferred colors as **Inferred** when recording them in a feature specification.

## Review Checklist

- [ ] Layout, dimensions, typography, and icons match the screen's reference screenshots.
- [ ] Both themes have been checked against the screen's screenshots or equivalent elements on other screens in the same theme.
- [ ] Interactions and screen states match the feature specification across platforms.
- [ ] Controls have accessible labels and usable touch targets. Text remains readable with font scaling and in both themes.
- [ ] Platform-specific deviations are documented.
