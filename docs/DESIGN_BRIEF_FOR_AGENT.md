# Instruction for the coding agent — flagship glassmorphic redesign of DEKIMU SCHOLAR

**Addressee:** the AI coding agent working in `C:\Users\Administrator\AndroidStudioProjects\DEKIMU2`.
**Owner involvement:** approve the direction and review the result on the phone; the owner does **not** download files, copy prompts, or run manual merge steps. The agent implements and verifies everything in this workspace.

## Objective

Replace the current conservative phase 2/3 polish (flat hairline cards, locked plain light theme) with a **visible, flagship, glassmorphic redesign** that makes DEKIMU Space Organization look world-class on first open. Timid token tweaks are not acceptable; this must be a clear visual transformation while preserving all real content and behavior.

## Project facts

- Java + XML + ViewBinding + Material 3; **no Compose migration**.
- Package `org.dekimu.scholar`, version `1.0.0` (`versionCode 1`), `minSdk 24`, `targetSdk 36`.
- Design tokens: `app/src/main/res/values/{themes,colors,styles,dimens,strings}.xml`.
- Layouts: `app/src/main/res/layout/` (~40 files); activity: `activities/MainActivity.java`.
- Real DEKIMU photography available in `app/src/main/res/drawable/`: `dekimu_gallery_01..04`, `dekimu_session_01..05`, `dekimu_learning_session_01`, `dekimu_founder_story_01..02`, `dekimu_chapter_community_01`, `dekimu_logo`.
- Current look for comparison: `store/feature-graphic-1024x500.png`, `store/screenshots/*.png` (real 24-bit device captures; `.artifacts/screenshots-legacy/01-home-outdated.png` is obsolete — ignore).

## Recommended flagship direction

**"Deep Navy + Luminous Glass"**: a rich deep-navy/teal editorial canvas with warm amber light accents and layered frosted glass surfaces over authentic DEKIMU photography. Keep light, high-contrast card surfaces only where small text needs them. Status/navigation bars and Android 15/16 edge-to-edge insets must match the chosen theme completely — no half-dark screens.

## Required glass system (implement properly)

1. Define reusable glass recipes in `res/drawable/` + `values/styles.xml`:
   - Frosted translucent fill (roughly 12–22% white or tinted navy over a deliberately lit backdrop), a crisp 1dp semi-white top/edge highlight stroke, soft ambient shadow, and a subtle scrim behind text to preserve WCAG AA contrast.
   - Put a real light source behind the glass (layered navy→deep teal→warm amber ambient gradient and/or authentic DEKIMU photo), never flat grey.
2. Real backdrop blur where supported:
   - `RenderEffect.createBlurEffect` on API 31+ for hero, frosted header, bottom navigation, and floating overlays, guarded by `Build.VERSION.SDK_INT`.
   - Graceful API 24–30 fallback: pre-blurred backdrop bitmap / tinted scrim + translucent glass. No crashes or unreadable text on older phones.
   - Do **not** apply live blur to every scrolling list row; use clean translucent/elevated cards in lists for smooth scrolling.
3. Apply consistently:
   - `activity_main.xml` + `MainActivity.java`: frosted glass bottom navigation with tinted active indicator; inset handling intact; honest offline strip remains readable and integrated.
   - `fragment_home.xml`: dramatic editorial hero over authentic DEKIMU photo with glass nameplate, frosted overline and glass CTA; distinctive numbered glass pillar tiles; refined featured-engagement card and horizontal photo carousel; stronger type scale and section rhythm.
   - All core screens (`fragment_opportunities.xml`, `fragment_scholarships.xml`, `item_scholarship_card.xml`, `fragment_explore.xml`, `fragment_about.xml`) and then every remaining screen so the whole app shares one design language.
   - Subtle Material ripple / press elevation and smooth Navigation Component transitions where safe.

## Hard constraints (never violate)

- Do **not** invent scholarships, users, reviews, ventures, founder facts, statistics, or testimonials. Restyle and present only existing real content.
- No ads, AdMob, analytics, advertising ID, IAP, fees, M-Pesa, payment steps, fake accounts, or stored credentials.
- DEKIMU Ventures stays removed; Learn limited to heading + owner-editable area; Ahlam Mohammad image-only; Founder's Story visitors' book imagery; `timetoplay.com` and Magnific context credits retained.
- Keep the 10-photo approval workflow and the role-gated Managing Director portal intact; enrollment still opens `mailto:info@dekimu.org`.
- Keep every existing view ID, navigation graph, click listener, `applicationId`, and version. Prefer XML/drawable/style edits; touch Java only for guarded blur/inset/motion code and update bindings if IDs change.
- No new third-party SDKs without checking Play Data safety and licensing.

## Execution & verification (agent does this)

1. State the concrete design spec briefly, then implement directly — no mockups-only replies.
2. Back up `app/src/main` to `.artifacts/` before large layout rewrites; never delete existing user work.
3. Run and fix errors until green:
   ```powershell
   $env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
   .\gradlew assembleDebug assembleRelease bundleRelease lintDebug --console=plain
   .\scripts\verify-play-build.ps1
   python .\scripts\verify-store-assets.py
   ```
4. Report changed files, remaining lint warnings, and what could not be verified without a device.
5. After owner visual check on the phone, recapture Play graphics as 24-bit PNG/JPEG with no alpha (`.\scripts\capture-play-screenshots.ps1 -InstallRelease`), keep all alt text ≤140 chars, and re-run `verify-store-assets.py`. For Play submission upload `app-release.aab`, never the APK.

## Implementation log — "Deep Navy + Luminous Glass" (Phase 4)

Executed directly in `app/src/main`; full pre-change copy preserved at `.artifacts/main-backup-before-glass` (175 files).

- **Canvas & light source:** `res/drawable/bg_app_canvas.xml` and `bg_glass_backdrop.xml` layer a navy→teal gradient with amber, teal and blue radial glows behind every screen; `themes.xml` uses the luminous window background with dark status/navigation bars and light system icons on all API levels (`values/bools.xml`, `values-v27/colors.xml`).
- **Glass recipes (new drawables):** `bg_glass_card.xml` (frosted pearl gradient + 1dp bright edge + offset ambient shadow), `bg_glass_dark.xml`, `bg_glass_header.xml`, `bg_glass_pill.xml`, and four tinted pillar sheets `bg_glass_pillar_1..4.xml`; upgraded `badge_background.xml`, `bg_empty.xml`, `bg_spinner.xml`, `bg_dialog_close.xml`, and `hero_overlay_light.xml` (still darkest at the bottom).
- **Real blur:** `activities/MainActivity.java` applies `RenderEffect.createBlurEffect(36f, 36f, Shader.TileMode.CLAMP)` to `vGlassBackdrop` only when `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S`, guarded by try/catch; API 24–30 keeps the soft layered radial glow fallback. No blur on scrolling list rows.
- **Chrome & navigation:** `activity_main.xml` adds `vGlassBackdrop`; toolbar uses frosted `bg_glass_header` with light title/icons; bottom navigation uses `bg_glass_dark` with `res/color/nav_item_tint.xml` (amber active item, light inactive items, white ripple). Insets, sync strip behavior, and repeated-title suppression unchanged.
- **Home:** glass nameplate and profile avatar pill; hero framed in `bg_glass_dark` with `bg_glass_pill` overline and glass-highlighted gold CTA; four numbered pillars converted to tinted dark glass with white/gold/ice typography; featured engagement and carousel cards use frosted glass; final CTA is a luminous dark glass statement. All approved copy, photography, credits, and `@+id`s retained.
- **Consistency across all screens:** all 34 layouts use the luminous canvas, frosted glass card fills/strokes/depth (`colors.xml`, `dimens.xml`, `styles.xml`), and dark glass headers; `fragment_scholarship_detail.xml` body sits in a frosted glass sheet; `fragment_scholarships.xml` search field is a frosted box; empty states are frosted panels.
- **Contrast & integrity checks:** `.artifacts/contrast_lint.py` reports 0 real dark-on-dark or light-on-light text issues (1 expected false positive: white text on a navy-filled email button). `.artifacts/verify_ids.py` confirms every pre-existing view ID is preserved (only `vGlassBackdrop` added). Diff vs backup: 43 modified files, 11 new resources; no Java changes outside guarded blur, no string/nav/click-listener/content changes.
- **Build & signing verification:** `assembleDebug assembleRelease bundleRelease lintDebug` → BUILD SUCCESSFUL, **0 errors**, 425 warnings (down from 441; all warnings, no new errors). `scripts/verify-play-build.ps1` passed: `org.dekimu.scholar`, `1.0.0 (1)`, APK and AAB signatures verified with upload key `cebcfcdef8e5078c59d47cf2ebf45719415fd3dcbb6e015632fd4a6e7e130387`. `scripts/verify-store-assets.py` passed for all currently present graphics.
- **Refreshed signed test APK:** published to the same prerelease URL `https://github.com/dancun-source/dekimu-scholar-privacy/releases/download/v1.0.0-test/app-release.apk` (7,434,926 bytes, SHA-256 `fba7a7ea232ba6753ab9a635822e19672ae59dbe0a791c8389602c9b8c1756b0`, public GET HTTP 200 + hash match). For Play upload use `app/build/outputs/bundle/release/app-release.aab` only.
- **Pending:** on-device visual sign-off of the updated signed APK and recapture of all Play graphics (including `01-home.png`) after the owner connects or installs the refreshed release build.
