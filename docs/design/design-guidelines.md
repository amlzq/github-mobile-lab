# Design Guidelines

This document defines the shared design guidelines for GitHub Mobile Lab.

The goal is to maintain visual consistency across Flutter, Jetpack Compose, SwiftUI, and React Native implementations while respecting each platform's native development conventions.

## 1. Design References

Use the following resources as the primary design references:

- **GitHub Mobile screenshots**: The visual baseline for page layouts, components, spacing, colors, and interaction states.
- **Primer Design System**: The reference for GitHub's visual language and design conventions.
- **Primer Octicons**: The preferred icon resource for GitHub-related interfaces.

Official resources:

- [Primer Design System](https://primer.style/)
- [Primer Octicons](https://primer.style/octicons/)
- [Octicons Design Guidelines](https://primer.style/octicons/design-guidelines/)

When implementing a feature, refer to the corresponding screenshots and feature specification. Avoid introducing visual elements that are not supported by the references unless required by platform conventions.

## 2. Cross-Platform Consistency

All platform implementations should follow the same visual baseline.

The following elements should remain consistent:

- Screen structure and layout hierarchy.
- Component dimensions and spacing.
- Typography hierarchy and text styles.
- Colors and visual states.
- Icon selection and appearance.
- User interaction behavior.
- Navigation structure and transitions.

Native implementations do not need to use identical APIs or internal component structures.

Platform-specific differences are acceptable when they are necessary to follow platform conventions or provide a better native experience. However, these differences should not change the intended product appearance or behavior.

## 3. Icon Resources and Priority

Use the following priority when selecting icons:

1. **Primer Octicons** — Preferred source.
2. **Similar icons from existing platform or icon libraries** — Use when an appropriate Octicon cannot be found.
3. **Custom drawing** — Use only when neither of the above options provides a suitable icon.

### 3.1 Primer Octicons

Search for an appropriate icon in the official Octicons library:

https://primer.style/octicons/

Guidelines:

- Prefer the exact icon used by GitHub Mobile.
- Choose the closest semantic and visual match.
- Pay attention to filled and outlined variants.
- Use the appropriate icon size and visual weight.
- Reuse the same icon consistently across platforms.

When necessary, download the SVG resource and include it in the relevant platform project.

### 3.2 Existing Icon Libraries

If no suitable Octicon is available, use a similar icon from an existing platform or icon library.

Examples include:

- Material Symbols / Material Icons.
- SF Symbols.
- Other existing icon resources already available in the project.

Prefer reusing existing dependencies over introducing new icon libraries solely for one or two icons.

### 3.3 Icon Size and Appearance

Follow the dimensions shown in the reference screenshots whenever possible.

Common icon sizes include:

- 12 px: Small inline icons.
- 16 px: Standard interface icons.
- 24 px: Larger actions and navigation icons.

These are reference sizes, not mandatory values. Adjust them when the original UI clearly uses a different size.

Keep icon alignment, proportions, visual weight, and color consistent across platforms.

## 4. Custom Icon Drawing

Custom drawing is the last resort.

Use it only when:

- No suitable Primer Octicon exists.
- Existing platform icon libraries cannot provide a sufficiently close match.
- The icon is visually important enough that a substitute would noticeably affect consistency.

When drawing custom icons:

- Match the reference icon's overall silhouette.
- Preserve proportions and visual balance.
- Follow consistent stroke width and line caps.
- Align shapes to the drawing grid where practical.
- Avoid unnecessary paths and excessive complexity.
- Ensure the icon scales cleanly at its intended display size.

Refer to the official [Octicons Design Guidelines](https://primer.style/octicons/design-guidelines/) for guidance on icon grids, stroke widths, corners, and geometry.

Custom icons should be implemented using the most appropriate drawing mechanism for each platform, such as CustomPaint in Flutter or native vector drawing APIs.

## 5. Typography, Color, and Spacing

Use the reference screenshots as the source of truth for typography, colors, and spacing.

### Typography

Maintain a consistent hierarchy for:

- Page titles.
- Section titles.
- Primary content.
- Secondary content.
- Supporting labels.
- Metadata and timestamps.

Use platform-native text rendering and font APIs where appropriate, while keeping font size, weight, line height, and hierarchy visually aligned.

### Color

Keep the following visual roles consistent:

- Primary text.
- Secondary text.
- Muted text.
- Background.
- Surface and card backgrounds.
- Borders and separators.
- Accent colors.
- Success, warning, and error states.

Prefer shared color definitions or theme tokens rather than scattering hardcoded color values throughout the implementation.

### Spacing and Layout

Follow the spacing and alignment visible in the reference screenshots.

Pay particular attention to:

- Screen edge insets.
- Horizontal and vertical padding.
- Component spacing.
- List item height.
- Section separation.
- Content alignment.
- Corner radius and borders.

Avoid introducing arbitrary spacing values without a visual reference.

## 6. Components and Interaction States

Components should look and behave consistently across platforms.

Pay attention to the following states where applicable:

- Default.
- Pressed.
- Focused.
- Selected.
- Disabled.
- Loading.
- Error.
- Empty.

Use platform-native interaction mechanisms where possible, but ensure that the resulting behavior matches the intended reference experience.

Reusable components should be preferred for repeated UI patterns. Shared visual rules should be centralized where practical.

## 7. Accessibility

Accessibility should be considered during implementation.

Guidelines:

- Provide accessible labels for interactive icons and controls.
- Maintain sufficient text and icon contrast.
- Do not rely on color alone to communicate important information.
- Support appropriate text scaling where possible.
- Ensure interactive elements have usable touch targets.
- Preserve meaningful accessibility semantics when composing custom components.

## 8. Implementation Notes

The project compares UI implementations across multiple frameworks. The goal is not to force identical implementation details, but to maintain a comparable visual and behavioral result.

- Follow the same design references across all platforms.
- Use platform-native components when they can reproduce the intended appearance.
- Avoid unnecessary custom implementations of standard platform controls.
- Keep reusable design tokens and components organized within each platform project.
- Avoid duplicating design definitions unnecessarily.
- Document significant platform-specific deviations when they affect visual consistency or behavior.

## 9. Review Checklist

Before considering a screen or component complete, verify:

- [ ] Layout matches the reference screenshots.
- [ ] Typography hierarchy is consistent.
- [ ] Colors and spacing are visually aligned.
- [ ] Icons follow the defined resource priority.
- [ ] Icon sizes, alignment, and visual weight are appropriate.
- [ ] Component states are implemented where applicable.
- [ ] Interactions behave as expected.
- [ ] Accessibility labels and semantics are provided.
- [ ] Platform-specific differences are intentional.
- [ ] The implementation remains consistent with other platform versions.

---

**References**

- [Primer Design System](https://primer.style/)
- [Primer Octicons](https://primer.style/octicons/)
- [Octicons Design Guidelines](https://primer.style/octicons/design-guidelines/)