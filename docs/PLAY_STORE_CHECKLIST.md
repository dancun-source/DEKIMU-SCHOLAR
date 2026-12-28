# DEKIMU SCHOLAR — Google Play release checklist

Last reviewed against official Play Console Help pages on **28 December 2026**.

## Current build identity

- Application ID: `org.dekimu.scholar` (**confirmed permanent by owner 28 Dec 2026; irreversible after first Play upload**)
- App name: **DEKIMU SCHOLAR**
- Version name: `1.0.0`
- Version code: `1` (must increase with every subsequent AAB upload)
- Min SDK: 24 (Android 7.0)
- Target SDK: **36 (Android 16)** — meets Google's requirement that new apps and updates target Android 16 (API 36)+ from **31 August 2026** (<https://support.google.com/googleplay/android-developer/answer/11926878>)
- Category: **Education**
- Free / contains ads / in-app purchases: **Free / No ads / No in-app purchases**

## Signed artifacts (rebuilt and re-verified 28 Dec 2026)

- Upload bundle: `app/build/outputs/bundle/release/app-release.aab` — signed and verified
- Device-test APK: `app/build/outputs/apk/release/app-release.apk` — signed and verified
- Upload keystore: `app/upload-keystore.jks` (keep private; back up offline)
- Signing credentials: `keystore.properties` (keep private; never commit or email)
- Key alias: `dekimu-upload`
- Upload certificate SHA-256:
  `CE:BC:FC:DE:F8:E5:07:8C:59:D4:7C:F2:EB:F4:57:19:41:5F:D3:DC:BB:6E:01:56:32:FD:4A:6E:7E:13:03:87`
- Upload certificate SHA-1:
  `29:51:16:8F:7B:F0:14:F7:6D:A2:02:CF:C8:3B:40:3C:4E:C6:5F:EC`

Enroll in **Play App Signing** using Google's generated app signing key for a new
app (recommended). `app-release.aab` is signed with your local *upload* key only.

## Build and verification commands

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
.\gradlew assembleDebug assembleRelease bundleRelease lintDebug --console=plain
.\scripts\verify-play-build.ps1
python .\scripts\verify-store-assets.py
python .\scripts\generate-feature-graphic.py   # only if regenerating the feature graphic
```

## Store graphics (Play format rules verified)

Play rules checked: app icon `512×512` 32-bit PNG with alpha (≤1024 KB, full square,
do not pre-round); feature graphic and screenshots **JPEG or 24-bit PNG (no alpha
channel)**, feature graphic `1024×500`, phone screenshots `320–3840 px` per side,
≤8 MB each, at least 2 screenshots (4+ at ≥1080 px recommended). Alt text is
supported/required per preview asset (≤140 characters, no “image of”).

| Asset | Status | Notes |
| --- | --- | --- |
| `store/icon-512.png` | Ready | 512×512, `colorType=6` (32-bit PNG), ~150 KB, corner alpha 255 (square, no rounded mask). |
| `store/feature-graphic-1024x500.png` | Ready | Regenerated 28 Dec 2026 via `scripts/generate-feature-graphic.py`: 1024×500, `colorType=2` (24-bit RGB, no alpha), 33 KB, clean margins, no “Free” badge (Play graphics discourage price words like “Free”). Alt text in `store/listing.md`. |
| `02-opportunities.png` | Ready | 1080×1920, 24-bit PNG (`colorType=2`), 316 KB. Alt text in `store/screenshots/README.md`. |
| `03-scholarships.png` | Ready | 1080×1920, 24-bit PNG, 308 KB. Alt text in README. |
| `04-explore.png` | Ready | 1080×1920, 24-bit PNG, 295 KB. Alt text in README. |
| `05-about.png` | Ready | 1080×1920, 24-bit PNG, 1.1 MB. Alt text in README. |
| `01-home.png` | **Needs recapture** | Old capture showed non-DEKIMU Annapolis hero + old brief intro; moved to `.artifacts/screenshots-legacy/01-home-outdated.png`. Run `scripts/capture-play-screenshots.ps1 -InstallRelease` with a connected device to regenerate all 5 (now writes 24-bit PNGs). |

- Four ready screenshots satisfy Play's minimum (2) and 4+ recommendation. They
  show the accurate “Offline - using saved DEKIMU content” strip from capture day.
  Review them visually; enable validated internet and recapture for cleaner store
  screenshots if desired.

## Play Console setup order

1. Create the app with the confirmed package name `org.dekimu.scholar`. The
   package name cannot be changed after the first upload.
2. Create app: App name `DEKIMU SCHOLAR`, default language `English (United States)`,
   type `App`, `Free`. Accept policy/export declarations.
3. Enroll in **Play App Signing**.
4. Complete store listing from `store/listing.md` (contact email `info@dekimu.org`,
   phone optional single number, website left blank unless real, category
   `Education`).
5. Upload graphics from the table above and paste the matching alt texts
   (including feature graphic alt text).
6. Complete **every card on App content** with
   `store/PLAY_CONSOLE_FORM_ANSWERS.md`. Play adds declarations over time — do not
   rely on old lists. Cards currently required/expected for this app:
   - **Privacy policy**: **`https://dancun-source.github.io/dekimu-scholar-privacy/`**
     (GitHub Pages from `dancun-source/dekimu-scholar-privacy`, published from
     `store/privacy-host/index.html`). Required **even when collecting no data**.
     Verify HTTP 200 publicly before submitting.
   - **Ads**: **No** (`No, my app does not contain ads`).
   - **App access**: all public content works without login; add one instruction
     explaining the Managing Director portal uses the device's own screen-lock
     PIN (and that the local Login screen does not require credentials). Paste the
     ready text in `store/PLAY_CONSOLE_FORM_ANSWERS.md`.
   - **Content rating (IARC)**: complete questionnaire (App, Educational). No
     violence/sex/profanity/drugs/gambling, no in-app UGC/social sharing, no
     in-app purchases, no unrestricted in-app web browser (links open external
     browser via `ACTION_VIEW`). Exact table in `store/PLAY_CONSOLE_FORM_ANSWERS.md`.
   - **Target audience**: **owner-confirmed 28 Dec 2026: `16–17` and `18 and over`
     (16+)**. Do not select under-16 age groups. This avoids Play's caution that
     `13–15` may be treated as child-directed in some locales for a
     university-scholarship app.
   - **Financial features declaration**: **mandatory for every app since
     30 Oct 2025, even if none.** Select **None** / no financial features (no fees,
     no payments, no wallets/loans — enrollment is an email request only).
   - **Data safety**: `No` data collected or shared (`store/data-safety.md`), same
     privacy policy URL, no account creation so no account-deletion URL, no
     independent security review performed. Save and submit so status is complete.
   - If shown: News apps = No, COVID-19 = No, Government = No, Health = No.
7. **Upload AAB to Internal testing** first:
   - Track: `Testing → Internal testing`. Create tester list (Gmail addresses),
     roll out release `1.0.0`, release notes in `store/PLAY_CONSOLE_FORM_ANSWERS.md`.
   - Review **Pre-launch report** (crashes, ANRs, accessibility, device screenshots)
     and fix any real issues.
   - Run on-device smoke test on a Play-installed or `-InstallRelease` build with
     the latest AAB-derived APK.
8. **Closed testing before Production:**
   - **Your account (confirmed by owner): Personal account created after 13 Nov
     2023.** Google requires **at least 12 testers opted in continuously for
     14 days** in closed testing before you can apply for production access
     (<https://support.google.com/googleplay/android-developer/answer/14151465>).
     Add 15–20 real testers for buffer, have them accept the opt-in URL and stay
     opted in ≥14 days, then apply for Production access and write an honest
     testing/feedback summary. Never buy fake tester farms.
   - (Organization accounts and personal accounts created on/before 13 Nov 2023 do
     not have this specific gate; not applicable here.)

## What is already connected (verified)

- Offline-first Room cache; app works without internet.
- Optional HTTPS opportunity refresh via `DEKIMU_API_BASE_URL` (currently empty,
  so live sync is disabled — no backend was invented).
- Fee-free email enrollment (`mailto:info@dekimu.org`); no M-Pesa/STK/payment UI.
- Local-only login screen that explicitly does not store or transmit credentials.
- Local bookmarks, archive choices, practice streak and photo-library workflow.
- Managing Director portal gated by device screen-lock credentials in release
  builds (debug builds only bypass for inspection).
- Opportunity administration reachable only inside the Managing Director portal;
  no public admin button/FAB in Scholarships Hub.
- Non-DEKIMU Annapolis graduation photo **removed** from app and assets; Home hero
  now uses authentic DEKIMU `dekimu_gallery_01.jpg`.

## External items still needed

1. **Public HTTPS privacy-policy URL** is now live:
   `https://dancun-source.github.io/dekimu-scholar-privacy/` (confirm HTTP 200
   after final Pages build, then paste into Play Console store listing and Data
   safety).
2. **Visual review of screenshots** by the user (assistant cannot inspect image
   aesthetics). Recapture `01-home.png` with a connected device if you want all 5
   screens including updated Home.
3. **Play Console account access** to create the app, upload the AAB, complete
   policy forms, run internal testing and recruit ≥12 closed testers for 14 days.
4. Optional for future updates: a real `DEKIMU_API_BASE_URL` (if live refresh is
   wanted). Adding accounts, analytics, server enrollment or cloud sync later
   requires updating the privacy policy and Data safety answers **before** release.

## Release verification (28 Dec 2026 local checks)

- `assembleDebug`: BUILD SUCCESSFUL
- `assembleRelease`: BUILD SUCCESSFUL
- `bundleRelease`: BUILD SUCCESSFUL (signed AAB)
- `lintDebug`: **0 errors, 438 warnings** (warnings remain hardcoded text/i18n/etc.; documented, not hidden)
- `verify-play-build.ps1`: package `org.dekimu.scholar`, version `1.0.0` (1), APK & AAB signatures verified
- Binary AAB/APK checks: `leadership_annapolis_graduation` and old “corrected
  placement brief” user-facing strings absent; new Home/Gallery copy present.
- Earlier on-device release smoke test (06 Dec 2026, TECNO KJ5 Android 13): passed
  for Home, Learn, Opportunities, Scholarships, Explore, Profile, Enrollment,
  Login, About and Managing Director credential gate; no fatal app exceptions.
  That pass used the **previous** release binary, so rerun a device smoke test on
  the rebuilt APK/AAB (especially Home hero and Gallery captions) once a device is
  connected.
