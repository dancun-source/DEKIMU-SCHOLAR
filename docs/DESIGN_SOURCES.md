# DEKIMU SCHOLAR — design sources & applied patterns

This document records **design inspiration only**. No third-party app artwork, screenshots, stock images, fonts, or proprietary assets are copied into the app. All in-app photography is authentic DEKIMU media bundled locally. No invented content is added.

## Source references consulted

1. **Material Design 3 — color system**  
   https://m3.material.io/styles/color/system/overview  
   Applied: semantic roles (`colorPrimary`, `colorSurface`, `colorOnSurface`, `colorOutline`, containers), accessible contrast, consistent surface hierarchy.

2. **Material Design 3 — components**  
   https://m3.material.io/components  
   Applied: cards, filter chips, text fields, buttons, bottom navigation, FAB, badges, app bars, reusable `Widget.Dekimu.*` styles.

3. **Android accessibility guidance**  
   https://developer.android.com/guide/topics/ui/accessibility  
   Applied: 48dp touch targets, content descriptions, readable text hierarchy, RTL support, no color-only meaning, adjustResize, contrast-safe ink/surface pairs.

4. **Duolingo core tabs redesign**  
   https://blog.duolingo.com/core-tabs-redesign  
   Applied: clear navigation hierarchy, strong section rhythm, friendly but professional accent use, simple reusable patterns.

5. **Linear UI redesign**  
   https://linear.app/now/how-we-redesigned-the-linear-ui  
   Applied: restrained accent, disciplined typography, low-noise surfaces, precise spacing, clean separation.

6. **Notion — how to create a design system**  
   https://www.notion.com/blog/how-to-create-a-design-system  
   Applied: reusable tokens/components, consistent naming, documented sources, scalable editing.

7. **Figma Online Learning App Design kit**  
   https://www.figma.com/community/file/1134363994710610029/online-learning-app-design  
   Applied: educational hierarchy, reusable learning/card patterns, light/dark balance inspiration; no assets copied.

8. **Mobbin Education mobile app inspiration**  
   https://mobbin.com/explore/mobile/app-categories/education  
   Applied: educational app patterns review; no screenshots or assets used.

9. **Coursera mobile app design inspiration**  
   https://screensdesign.com/showcase/coursera-grow-your-career  
   Applied: clear course/category hierarchy, natural offering placement, structured expandable sections; no Coursera assets used.

## Applied to DEKIMU SCHOLAR

- **App name**: DEKIMU SCHOLAR.
- **Palette**: deep slate navy, restrained amber, calm professional blue, clean neutrals, accessible ink, soft pillar tints, no saturated clutter.
- **First page**: light `surface_canvas`, white cards, subtle `hero_overlay_light`, no dark page blocks.
- **Typography**: existing system sans with editorial scale; clear hierarchy; no invented fonts.
- **Cards**: consistent `Widget.Dekimu.Card`, `Card.Flat`, `Card.Selectable`, `Widget.Dekimu.Card.Light/Dark`.
- **Controls**: `Widget.Dekimu.Button.Primary/Secondary/Tertiary/Link/Outline*`, `Widget.Dekimu.Chip`, `Widget.Dekimu.TextInput`, `Widget.Dekimu.Badge`, `Widget.Dekimu.Toolbar`, `Widget.Dekimu.FloatingActionButton`.
- **Bottom navigation**: HOME / LEARN / OPPORTUNITIES / EXPLORE / PROFILE, light surface.
- **Toolbar**: light, low-elevation, clear titles, back/up support.
- **Offline/local-first**: authentic photos bundled; Room-backed content; no Google Photos source links; no stock/Unsplash.
- **Security**: `network_security_config.xml`, no cleartext; deep links; no invented account/backend claims.
