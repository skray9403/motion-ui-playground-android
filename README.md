# Motion UI Playground (Native Android Jetpack Compose)

A standalone, plug-and-play native Android Jetpack Compose app for assembling interactive multi-screen UI prototypes, tuning per-element spring physics & enter/exit transitions at 120Hz, playing through the prototype like a real app, and exporting a 1-click **Gemini Handoff Spec** (`.md` + JSON) or Compose/SwiftUI code.

## Highlights
- **Strict Shell Toggle**: Switch between **Google Material 3 Expressive** (solid tonal dark surfaces, zero glass, `26.dp` cards) and **Apple HIG** (dark surfaces, crisp hairlines, `#0A84FF`).
- **9 Design Languages**: Material 3 Expressive, Apple HIG, GNOME GTK4 / Libadwaita, Teenage Engineering, IBM Carbon, JetBrains IntUI, Neo-Brutalism, Nothing OS, and Microsoft Fluent 2.
- **12 Interactive Compose Blocks**: Top App Bar, Search Bar, Segmented Tabs, Expandable Card, Toggle Row, Action Buttons, Swipeable List Row, Accordion, Popover, Bottom Sheet Trigger, Toast Banner, and FAB.
- **Per-Element Transitions & Live RK4 Physics Tuner**: Configure Enter Transition, Exit Transition, Enter Stagger Delay (`0–600ms`), On-Tap Navigation / Back / Bottom Sheet / Toast actions, and live Stiffness / Damping Ratio / Mass sliders with real-time Canvas displacement + velocity curves.
- **Play Mode + 1-Click Export to Gemini**: Test your assembled app natively at 120Hz, then copy or share the complete Markdown + JSON spec straight into the Gemini Android app via the native Android Share Sheet.

## Build Debug APK
GitHub Actions (`.github/workflows/build-apk.yml`) automatically runs `gradle testDebugUnitTest` and `gradle assembleDebug` on every push to `main` and uploads `motion-ui-playground-debug-apk` (`app-debug.apk`).
