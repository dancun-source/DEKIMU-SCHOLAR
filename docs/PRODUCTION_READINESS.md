# DEKIMU SCHOLAR — production readiness review

Goal: a professional, premium, reliable, honest app—not a claim that the repository is “worth a million dollars.” Value comes from real DEKIMU content, reliable engineering, verified accessibility, secure operations and a defensible backend; this local build cannot certify revenue or market value.

## Current engineering state

- Java + XML + ViewBinding; no Kotlin/Compose.
- Material 3 design system; balanced light surfaces; no dark home page.
- Bottom navigation: HOME / LEARN / OPPORTUNITIES / EXPLORE / PROFILE.
- Offline-first Room database for scholarships/opportunities and the local photo library.
- Local `LearningProgressStore`; no fake account/cloud sync.
- Online/offline foundation: `NetworkMonitor`, `ContentSyncManager`, and `HttpRemoteContentSource` refresh Room-cached opportunities when connectivity and `DEKIMU_API_BASE_URL` are configured; the app remains usable offline from the local cache.
- Coursera + Duolingo + Quizlet + Anki + Khan pattern audit in `docs/COURSERA_DUOLINGO_FEATURE_PARITY.md`.
- Authentic DEKIMU photography for people/events. Home's hero banner now uses authentic DEKIMU gallery photography (`@drawable/dekimu_gallery_01`). On 28 Dec 2026 we removed `leadership_annapolis_graduation.jpg` (a 2005 U.S. Naval Academy graduation photo from Wikimedia Commons, not DEKIMU) which had previously been Home's hero with a DEKIMU alt text; it is confirmed absent from the rebuilt APK and AAB. The Chapters/community visual is credited to timetoplay.com and About uses a credited Magnific context image; neither is presented as DEKIMU event evidence. No Unsplash/AI-generated/Google Photos source.
- The Founder's Story uses the visitors' book photograph for its hero, secondary image and Home card; the separately supplied portrait brief is not displayed.
- Corrected ten-image photo placement brief applied; see `docs/PHOTO_SESSIONS.md` and `docs/IMAGE_SOURCES.md`.
- DEKIMU Ventures has been removed from navigation, Home, Explore, data and every visible app reference.
- Learn is intentionally blank for the owner to edit; only the DEKIMU Learning heading and an owner-editable area remain.
- About DEKIMU contains only real DEKIMU information (who's who, vision, mission, values, activities and contact), plus one credited Nairobi context image.
- Profile practice area and the Practice screen show only the DEKIMU practice streak; XP, daily goals, mistake review and third-party course copy have been removed.
- Photo library supports upload/import, replace, edit, review, approve, reject, publish, archive/unpublish, restore, reorder, preview, audit history and deletion; see `docs/PHOTO_LIBRARY_WORKFLOW.md`.
- Managing Director portal is a separate management surface with a release-build device-credential gate; debug builds bypass it for inspection.
- No invented content, courses, users, badges, certificates, ventures, founder facts, scholarship fields, reviews or results.
- Network security config; no cleartext; HTTPS-only remote sync contract.
- `lintDebug`: **BUILD SUCCESSFUL**, 0 errors, 438 warnings (re-verified 28 Dec 2026); `assembleDebug`, `assembleRelease` and `bundleRelease`: **BUILD SUCCESSFUL**.
- Release minification/shrinking configured; `proguard-rules.pro` added; `targetSdk=36`.
- Play identity: application ID `org.dekimu.scholar`, version name `1.0.0`, version code `1`.
- Release signing is configured through the local `keystore.properties` + `app/upload-keystore.jks` upload key. The signed APK and AAB are verified; both are ignored by Git.
- `docs/DESIGN_SOURCES.md` and `docs/COURSERA_DUOLINGO_FEATURE_PARITY.md`.

## Play release packaging

- Upload bundle: `app/build/outputs/bundle/release/app-release.aab`
- Signed test APK: `app/build/outputs/apk/release/app-release.apk`
- Upload keystore: `app/upload-keystore.jks` (alias `dekimu-upload`)
- Signing credentials: `keystore.properties` (local only, ignored by Git)
- Upload certificate SHA-256: `CE:BC:FC:DE:F8:E5:07:8C:59:D4:7C:F2:EB:F4:57:19:41:5F:D3:DC:BB:6E:01:56:32:FD:4A:6E:7E:13:03:87`
- Store copy and assets: `store/listing.md`, `store/icon-512.png` (512×512 32-bit PNG, square), `store/feature-graphic-1024x500.png` (regenerated 28 Dec 2026 as 24-bit RGB PNG with no alpha and no “Free” wording).
- Privacy policy: live public HTTPS URL `https://dancun-source.github.io/dekimu-scholar-privacy/` (GitHub Pages, `dancun-source/dekimu-scholar-privacy`), published from `store/privacy-host/index.html` (same content as `store/privacy-policy.html`). Required by Play even with zero data collection.
- Data safety draft: `store/data-safety.md`.
- Play Console form answers (all declarations, content rating, App access, alt texts, Financial features declaration): `store/PLAY_CONSOLE_FORM_ANSWERS.md`.
- Play Console checklist: `docs/PLAY_STORE_CHECKLIST.md`.
- Verification commands: `.\scripts\verify-play-build.ps1` and `python .\scripts\verify-store-assets.py`.
- Screenshots: four current real 1080×1920 captures (`02`–`05`) are in `store/screenshots/`, all converted to 24-bit PNG without alpha as Play requires; they still need user visual review and show the honest offline strip. `01-home.png` from 06 Dec was moved out of `store/screenshots/` because Home's hero and intro changed; recapture with `.\scripts\capture-play-screenshots.ps1 -InstallRelease` (now writes 24-bit PNGs) when a device is connected.

The signed AAB is ready to upload and the signed release has passed an on-device smoke test. The app is not ready for public production until the remaining Play Console listing, screenshot review, privacy-policy hosting and submission checks are complete.

## Android app checklist

### Required before production
- ~~Real applicationId (not `com.example.*`)~~ — now `org.dekimu.scholar`, confirmed permanent by owner on 28 Dec 2026.
- Versioning: start at `1.0.0` / versionCode `1`; increment for every upload.
- ~~Real release keystore~~ — upload key configured locally and ignored by Git; back it up and use Play App Signing.
- ~~`assembleRelease` / `bundleRelease` verified~~ — signed APK and AAB verified.
- Play App Signing, privacy policy URL, Data safety, permissions and content rating still need Play Console completion.
- App icon + launcher + monochrome/adaptive icon review; Play icon and feature graphic generated in `store/`.
- ~~Phone screenshots still needed from a connected device~~ — four 24-bit 1080×1920 release-build captures (`02`–`05`) are in `store/screenshots/` and pass Play format rules; user visual review remains, and `01-home.png` needs recapture after the Home hero change.
- ~~Minify/shrink release tested on device~~ — signed release APK installed and smoke-tested on the TECNO KJ5; no fatal app exception observed.
- Accessibility review: TalkBack, contrast, 200% text, RTL, 48dp, keyboard/DPAD, reduced motion.
- Multi-device testing: small/large screens, tablets, landscape, dark mode decision, API 24+.
- Network error/offline/empty/loading states on every screen.
- Crash/ANR reporting + analytics with consent (not added; no analytics or tracking SDK is shipped).
- Logging review; no secrets/tokens.
- Performance profiling: cold start, frames, memory, image size, RecyclerView, database queries.
- Security review: backup rules, data extraction, deep links, intent handling, exported components, network, SQL/Room.

### Learning/product requirements before calling it complete
- Real DEKIMU content with source citations and review workflow.
- Course/program model, not just catalogue cards.
- Weekly modules; video/audio/readings; transcripts/subtitles; downloads; resume.
- Quizzes with explanations; assignments; rubrics; grades; due dates; attempts; best score.
- Peer review; discussions; notifications; offline sync; conflict handling.
- Notes; bookmarks; search; saved coursework; cross-device sync.
- Certificates/verification policy if offered.
- Real practice content; spaced repetition and review; the current app has only a local DEKIMU practice streak.
- Real account/backend/auth; secure token storage; account deletion; data export.
- Admin/backend for scholarships and content; role permissions; audit logs.
- No invented founder facts; no invented ventures; no invented scholarships; no invented reviews; no invented certificates.

## Device verification performed

- TECNO KJ5, serial `11139553BM006922`, Android 13. Reconnected on 06 Dec 2026 for the final debug and signed-release pass.
- The debug APK and signed release APK were installed and launched as `org.dekimu.scholar`. Home, Learn, Opportunities, Scholarships, Explore, Profile, Enrollment, Login, About and the Managing Director credential gate were opened through the app's `--es goto` navigation test extra; no fatal app exception appeared in logcat.
- The signed release APK was installed after removing the debug build, so the package/signature migration path is verified on-device.
- The Managing Director gate opened the device credential prompt in the release build, confirming the debug bypass is not active in production.
- Home verified: corrected institutional-engagement intro, full-width featured Lumumba card, Cuba and Vice Chancellor cards, visitors' book founder imagery, credited timetoplay.com community visual, chapters card, and navigation shell with no Ventures entry. The hero is tall enough for the full “EXPLORE DEKIMU” button to remain visible.
- Founder's Story verified: visitors' book remains the first-page hero and the secondary image, with the supplied portrait brief no longer displayed.
- Gallery verified: corrected captions for the Senior Counsel, Lumumba, unconfirmed office, Uganda flag, visitors' book, public-speaking and school-outreach photographs; status/category chips present.
- Chapter screen verified: credited timetoplay.com community image with DEKIMU chapter copy and no invented institution details.
- About verified: Magnific context image with on-screen credit and no invented DEKIMU claims.
- Explore verified: leadership list shows the founder, vice chairperson, organising secretary and media desk; Ahlam Mohammad's card renders the supplied portrait image only, with no association wording, poster text, biography or contact details.
- Learn verified: only the DEKIMU Learning heading and an empty owner-editable area; no notes, search or drive link.
- Opportunities verified: "Explore by type" and "Recently added" headings are clearly visible.
- Profile and Practice verified: practice area shows only the DEKIMU practice streak, with no XP, daily goals, mistakes or third-party course references.
- Offline mode verified with no validated internet: the status strip shows “Offline — using saved DEKIMU content”; Home, Opportunities, Scholarships Hub, Enrollment and Account screens remain usable from local data. Scholarships Hub shows “Last updated … saved on this device; available offline.”
- Online refresh was not exercised end-to-end because no DEKIMU API endpoint is configured and the test device had no validated internet. The refresh path is compiled and linted; it needs a real endpoint for integration testing.
- No fatal `org.dekimu.scholar` exception observed in checked logcat.

## Enrollment and account verification

- Enrollment copy and controls: no registration fee, M-Pesa prompt, STK push, or payment step remains. The form validates details and opens the device email app addressed to `info@dekimu.org`.
- Account screen: login/sign-up modes, field validation, password visibility toggle and rotation state are configured; it remains offline and does not store or transmit credentials.
- `assembleDebug` and `assembleRelease` succeed; the rebuilt release APK contains no enrollment-fee string.
- Device verification on the TECNO KJ5: enrollment shows name/email/optional phone, no fee or payment controls, and the email-request action; the account screen shows login/sign-up modes, password visibility and the honest offline message. No app crash was observed.

## Online/offline foundation

- `NetworkMonitor` observes validated internet connectivity and updates the UI on the main thread.
- The app always reads Room first. A connection is never required to open Home, Learn, Opportunities, Explore, Gallery, Chapters, About, Founder, FAQ, Contact, Practice, Profile or the photo library.
- `ContentSyncManager` refreshes opportunities only when the device is online and a real API base URL was supplied at build time.
- Configure with `-PDEKIMU_API_BASE_URL=https://api.example.org/v1` (or the matching Gradle property in CI). Without it, live sync remains disabled and the app stays local-only.
- Contract: `GET {baseUrl}/scholarships` returns a JSON array, or `{"items":[...]}`. Required fields are `id` and `title`; the remaining `ScholarshipItem` fields are optional.
- Failed refreshes leave the last good Room snapshot untouched. Local bookmarks, archive decisions and closed overrides are preserved when remote items are merged.
- The status strip appears for offline, syncing and failed refresh states; debug builds also show when sync is not configured.
- See `docs/ONLINE_OFFLINE.md` for the full contract and behavior.

## Honest current gaps

- Not a full Coursera/Duolingo clone; patterns are applied, not proprietary feature copying.
- No real course/video/quiz/assignment backend yet.
- No production API is shipped. Without `DEKIMU_API_BASE_URL`, online refresh stays disabled; the app remains a local-first build.
- Remote sync currently refreshes opportunities only. Auth, enrollment, practice progress and the photo library remain device-local until real APIs and server-side authorization exist.
- No remote-deletion propagation: a local opportunity is not removed just because it is absent from a remote response.
- No real cloud sync/auth/notifications/leaderboards/certificates.
- Enrollment is an email request only; no server-side enrollment record, fee, or payment flow exists.
- No real server-side role authorization; the Managing Director device gate is local-only.
- No server-side photo rights, consent, retention, takedown or audit workflow yet.
- `lintDebug` passes with **0 errors and 438 warnings** (re-run 28 Dec 2026), e.g. hardcoded text, unused resources, i18n, overdraw; these are not hidden.
- Release minification is configured, the signed AAB exists and the signed release has passed on-device smoke testing. Play App Signing enrollment, a public privacy-policy URL and visual review of the captured store screenshots are still required before shipping.
- Full TalkBack, large-text, contrast, RTL, tablet/landscape and reduced-motion review remains outstanding.
