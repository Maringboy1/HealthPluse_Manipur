# HealthPulse Manipur Design System

This is the shared design reference for the native Android app. It records the current theme tokens and sets implementation guidelines; it does **not** assert that every screen has already passed a visual, accessibility, or motion audit.

## Stack and visual direction

- Kotlin, Jetpack Compose, and Material 3.
- Calm, high-contrast healthcare surfaces using the existing blue/teal brand palette and slate neutrals.
- Prefer direct hierarchy and readable content over decorative gradients, nested cards, or unnecessary controls. Preserve existing screen behavior and data flow unless a change is explicitly requested.
- Keep the current Manipur map/outline unchanged unless the user explicitly asks to change it.

## Typography

The theme is defined in `app/src/main/kotlin/com/example/hackathon/ui/theme/Type.kt`:

- `ModernDisplayFontFamily` (Plus Jakarta Sans) is used for display and headline styles.
- Material body text uses the system default sans-serif for script coverage.
- `BodoniFontFamily` is available for selected display treatments; use it sparingly and do not apply it to ordinary body text.

Use Material 3 typography roles where possible instead of adding one-off sizes. Preserve line-height and allow longer localized text to wrap.

## Color tokens

The source of truth is `ui/theme/Color.kt` and `ui/theme/Theme.kt`.

| Token | Light value | Dark value | Intended meaning |
|---|---|---|---|
| Primary | `#0B4F6C` | `#83C9D2` | Main actions and focus |
| Secondary | `#0F766E` | `#75CFC0` | Supporting actions |
| Tertiary | `#375A7F` | `#A8C8E3` | Supporting information |
| Background | `#F7F8F3` | `#202B2C` | Screen canvas |
| Surface | `#FFFFFF` | `#2B3838` | Cards and overlays |
| Health green | `#047857` | `#065F46` | Positive/success state |
| Health amber | `#B45309` | `#92400E` | Caution state |
| Health red | `#B91C1C` | `#991B1B` | Emergency/error state |

Use semantic `MaterialTheme.colorScheme` roles for standard controls and the health status tokens for explicit clinical states. Check text contrast in both themes when adding a color combination.

## Layout and interaction

- Use consistent screen gutters and spacing; the existing UI commonly uses 8dp increments with 4dp adjustments for compact controls.
- Make primary actions easy to find and keep interactive targets at least 48dp where practical.
- Keep labels concise, but do not remove instructions needed for safety or informed consent.
- Give controls clear labels/content descriptions and visible focus/pressed/disabled states.
- Test long text, large system font settings, small screens, and non-Latin scripts before release.

These are design standards, not a verified statement that all current screens meet every criterion.

## Motion

Motion should communicate a state change, preserve spatial context, or provide feedback; avoid motion that delays frequent tasks or adds decoration without meaning. Use the existing Compose animation APIs and theme patterns.

`Navigation.kt` currently uses slide/fade screen transitions, and some screens have their own tab or content transitions. Motion behavior is not controlled by one app-wide reduced-motion setting today. When adding or changing animation, respect Android's system animation settings where feasible, avoid animating layout-heavy properties during scrolling, and verify the result on a real device.

## Accessibility and safety

- Preserve readable contrast and support Android font scaling.
- Pair meaningful icons with accessible text or content descriptions.
- Keep emergency actions prominent, but do not imply that an SMS, push notification, or dialer launch confirms help has arrived.
- Treat facility, location, translation, and health information as data that may be incomplete; communicate uncertainty clearly.
