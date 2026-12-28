# DEKIMU SCHOLAR design system

This document records research and implementation choices. It is not a claim to copy Binance, Coursera, Duolingo, Quizlet, Anki, Khan Academy, Material, or any proprietary design. No third-party screenshots/assets are bundled. No invented content is added.

## Research sources

- Clickworker public CSS palette variables (`--hp-navy #071F2D`, `--hp-navy-raised #10283A`, `--hp-accent #ee7620`, `--hp-accent-dark #c25e14`, `--hp-text #1b2430`, `--hp-muted #4a5668`, `--hp-line #e3e7ed`, `--hp-soft #f5f7fa`, yellow `#f8b02f`): https://www.clickworker.com
- Clickworker Android app for design reference: https://play.google.com/store/apps/details?id=com.clickworker.clickworkerapp
- Material Design 3 color system: https://m3.material.io/styles/color/system/overview
- Material Design 3 color roles: https://m3.material.io/styles/color/system/how-the-system-works
- Android Material 3 theming codelab: https://developer.android.com/codelabs/m3-design-theming
- WCAG typography/touch guidance: https://www.w3.org/TR/WCAG22/
- Android accessibility: https://developer.android.com/guide/topics/ui/accessibility
- Coursera mobile patterns: https://www.classcentral.com/help/coursera-mobile-app
- Coursera Google Play listing: https://play.google.com/store/apps/details?id=org.coursera.android
- Duolingo gamification case study: https://www.trophy.so/blog/duolingo-gamification-case-study
- Duolingo UX/UI benchmark: https://alejandroiriondo.com/duolingo-the-best-ux-ui-benchmark
- Quizlet/Anki spaced repetition notes: https://longtermemory.com/b/does-quizlet-have-spaced-repetition ; https://docs.ankiweb.net/manual/background
- Khan Academy mastery: https://www.khanacademy.org/khan-for-educators/

## What to add / keep

### Content
- Keep the real DEKIMU sections: Home, About (who's who, vision, mission, values, activities and contact), Public Speaking, Leadership Excellence, Mental Wellness, Academic Excellence, Programs, Gallery, Leadership, FAQ, Contact, Enrollment, Profile, Login/Sign Up.
- Learn is intentionally blank for the owner to edit; only the DEKIMU Learning heading and an empty editable area remain.
- Opportunities expandable beyond scholarships: Scholarships, Fellowships, University, Leadership, Academic, Entrepreneurship, Other.
- Offline-first saved content; Last updated; no claim live data is current offline.
- Chapters generic; no hard-coded MKU.
- Founder documentary; no invented biography/dates/awards/achievements.
- DEKIMU Ventures is fully removed; no venture model, screen, card or copy remains.
- Practice: DEKIMU practice streak only; no XP, daily goal, mistake review or third-party course copy.
- Authentic local DEKIMU imagery for people/events. The Chapters/community visual is credited to timetoplay.com and About uses a credited Magnific context image; both are labelled as non-DEKIMU context. No Unsplash/AI-generated/stock/Google Photos source links.

### Design
- Light professional app; no dark full-page Home.
- Material 3 semantic roles.
- Clickworker-style professional palette applied without copying logo/assets: deep navy `#071F2D`, raised navy `#10283A`, orange `#EE7620`, orange-dark `#C25E14`, yellow `#F8B02F`, soft `#F5F7FA`, line `#E3E7ED`, ink `#1B2430`, muted `#4A5668`.
- Calm blue retained only for information/accessibility/status, not as the main brand accent.
- Clean neutral surfaces; no dark full-page Home.
- Typography scale; 48dp touch targets; 8dp min spacing; RTL; scalable text; contrast; no colour-only info.
- Consistent cards, chips, buttons, inputs, badges, toolbar, FAB.
- Photographic hero with subtle scrim; not darker whole page.

## Colour tokens

- `navy_950/900/800/700/600/500`
- `gold_700/600/500/400/100/50`
- `edu_blue`, `edu_blue_dark`, `edu_blue_light`
- `surface_white`, `surface_canvas`, `surface_variant`, `line`
- `ink_900`, `ink_700`, `ink_500`, `ink_400`, `ink_300`
- `state_success`, `state_warning`, `state_danger`, `state_info` + backgrounds
- pillar accents: speaking / leadership / mental / academic
- Material 3 roles: primary/onPrimary, containers, secondary/onSecondary, tertiary/onTertiary, surface/onSurface, surfaceVariant/onSurfaceVariant, outline, scrim.
- Semantic opportunity colors; never colour-only.

## Production gaps
- Need real content source review and backend.
- Need full accessibility testing: TalkBack, 200% text, contrast, RTL, keyboard/DPAD, motion, dark-mode decision.
- Need real notifications, sync, auth, certificates, leaderboards only if implemented and privacy-reviewed.
- Need release signing, store assets, privacy/terms, data safety, crash/performance monitoring.
- Lint passes but warnings remain; not a claim of perfect quality.
