# Play Console — copy-paste form answers

Use these answers with the signed upload bundle:

- Upload bundle: `app/build/outputs/bundle/release/app-release.aab`
- Package: `org.dekimu.scholar` (irreversible after the first upload)
- Version: `1.0.0` (`versionCode 1`), `minSdk 24`, `targetSdk 36`
- Track recommendation: **Internal testing** first, then **Closed testing**, then
  **Production** after policy and device checks pass.

> Owner decisions confirmed 28 Dec 2026: package name `org.dekimu.scholar` is
> permanent; target audience is **16+** (`16–17` and `18 and over`); Play account
> is a **personal account created after 13 Nov 2023** (12+ closed testers for
> 14 days required before production). Privacy policy is live at
> `https://dancun-source.github.io/dekimu-scholar-privacy/` (GitHub Pages).
> Still outstanding: screenshot visual review, Play Console upload/forms, and
> closed testing. Do not upload `keystore.properties` or `app/upload-keystore.jks`
> anywhere except Google's documented upload-key reset flow if Google specifically
> requests the public key/PEM later.

## 1. Create app

| Field | Answer |
| --- | --- |
| App name | `DEKIMU SCHOLAR` |
| Default language | `English (United States)` (`en-US`) |
| App or game | `App` |
| Free or paid | `Free` |
| Declarations | Tick **Developer Program Policies** and **US export laws** confirmation boxes only after reading them (there is no payment/export-restricted crypto code in this app). |

## 2. Main store listing (`Grow users` → `Store presence` → `Main store listing`)

- **App name:** `DEKIMU SCHOLAR` (14 characters; limit 30)
- **Short description** (71 chars; limit 80):
  ```
  Scholarships and leadership opportunities for Africa's next generation.
  ```
- **Full description** (limit 4000):
  ```
  DEKIMU SCHOLAR is the mobile hub for DEKIMU Space Organization.

  Browse scholarships, fellowships, university opportunities and leadership programmes. Save opportunities, follow deadlines, and open the official application pages.

  Explore DEKIMU's story, institutional engagements, chapters, gallery and leadership work. Enrollment requests are sent directly to the DEKIMU team by email. There is no enrollment fee and no payment step.

  The app is offline-first: saved opportunities and DEKIMU content remain available without internet. When DEKIMU publishes live content, the app refreshes over HTTPS and keeps your saved items.

  DEKIMU SCHOLAR is free to use.
  ```
  Note: last paragraph reflects design intent for optional sync; no live API URL
  is configured in the current build, so today content refreshes only when a
  `DEKIMU_API_BASE_URL` is supplied at build time. Keeping this conditional
  wording is accurate because it states *when* live content is published.
- **App category:** `Education` (Store settings → Category). Tags: choose up to 5
  relevant Play tags such as `Education`, `Reference`, `Student` (select only tags
  Play actually offers; do not force non-existent tags).
- **Contact email:** `info@dekimu.org` (required and public).
- **Contact phone:** optional and public. Leave blank unless DEKIMU wants
  `0706 822 796` displayed publicly on Google Play. (Do not paste the `/` combined
  string from `store/listing.md` into the phone box; Play expects a single phone
  number.)
- **Website:** leave blank unless DEKIMU has a real public website URL. Do not
  invent one.
- **Privacy policy URL:** `https://dancun-source.github.io/dekimu-scholar-privacy/`

### Graphic assets and alt text

Play alt text limit is **140 characters**. Do not start with “image of” or
“photo of”.

- **App icon:** `store/icon-512.png` — `512×512`, 32-bit PNG (`colorType=6`),
  ~150 KB, full square with no transparent rounded corners.
- **Feature graphic:** `store/feature-graphic-1024x500.png` — `1024×500`, 24-bit
  RGB PNG without alpha (`colorType=2`), regenerated via
  `scripts/generate-feature-graphic.py`, with no price/promotional words such as
  “Free”.
  - **Feature graphic alt text (121 chars):**
    `DEKIMU SCHOLAR cover graphic listing scholarships, fellowships, leadership opportunities, offline access and official links.`
- **Phone screenshots:** JPEG or 24-bit PNG (no alpha), each side `320–3840 px`,
  up to 8 MB per image; minimum 2 required, 4+ recommended at ≥1080 px. Play now
  asks for alt text on uploaded preview assets — use the per-file alt texts in
  `store/screenshots/README.md` (all under 140 characters).
  - Currently ready in `store/screenshots/` (all 1080×1920, 24-bit PNG, no alpha):
    `02-opportunities.png`, `03-scholarships.png`, `04-explore.png`, `05-about.png`.
  - `01-home.png` from 06 Dec was moved out of the upload folder because Home's
    hero photo and intro copy have since changed. Regenerate it with
    `.\scripts\capture-play-screenshots.ps1 -InstallRelease` when the TECNO device
    is connected.
  - Existing captures show the honest “Offline - using saved DEKIMU content” strip
    because the test device had no validated internet. Review visually before
    upload; enable internet and recapture if you prefer a clean status bar.

## 3. App content declarations (`Policy and programs` / `Monitor and improve` → `App content`)

Complete every declaration card shown on your app's **App content** page.
Play adds new mandatory declarations over time, so rely on the console's cards
plus these verified requirements:

### Ads
- **Does your app contain ads?** `No, my app does not contain ads`
- Basis: no ad SDK, no banners/interstitials/rewarded ads, no ad network
  permission or tracking code. External scholarship links open official
  application pages in the external browser.

### App access
- **Question:** `Do all users have access to all features of your app without restrictions?`
  (In current Play wording: App access → “Add new instructions” if any part of the
  app is restricted.)
- Recommended selection: indicate that **part of the app is restricted** (the
  Managing Director portal is behind a device-credential screen lock), then add
  one instruction item. The text below is under Play's 500-character instruction
  limit (check the live counter):

  **Name:** `Public content and device-locked admin`
  **Instructions** (412 chars):
  ```
  All scholarships, opportunities, Learn, Explore and About content work without an account. The Account/Login screen only validates text locally and never sends or stores credentials, so leave fields blank. The Managing Director portal opens your device's screen-lock credential prompt (use the test device's own PIN/pattern); it manages only photos and items stored on that device. Public content needs no login.
  ```
- Do **not** give DEKIMU admin passwords or claim a backend login exists. None
  exists.

### Privacy policy
- **URL:** `https://dancun-source.github.io/dekimu-scholar-privacy/` (same as store listing)
- Must return HTTP 200 publicly, without login, cookies consent wall blocking
  content, or IP restrictions, and be served over HTTPS. Use your own domain,
  GitHub Pages, or another static HTTPS host. **`store/privacy-host/index.html`
  is already prepared** with that exact filename for static hosts (drag the
  `store/privacy-host` folder into Netlify Drop, or upload `index.html` to a
  GitHub Pages root).

### Content rating (IARC)
Start the questionnaire; select **App** (not Game), category **Reference, News,
or Educational** / **Educational** if offered a subtype. Use these factual
answers based on the app's code and content:

| Question topic | Answer | Why |
| --- | --- | --- |
| Violence (cartoon, fantasy, realistic), blood, gore | `No` | No violence depicted. |
| Sexual content, nudity, provocative themes | `No` | None. |
| Profanity, crude humor, hate speech | `No` | None. |
| Alcohol, tobacco, drugs or controlled substances references/encouragement | `No` | None. |
| Horror / fear / disturbing content | `No` | None. |
| Gambling, simulated gambling, betting, lotteries, contests with cash prizes offered by the app | `No` | Scholarships are external opportunities, not games of chance or in-app contests with prizes. |
| User-generated content / users interacting or sharing content with other users inside the app | `No` | No in-app chat, comments, feeds, or user-to-user sharing. Enrollment opens the user's own email app via `mailto:` after user review. |
| Unrestricted internet access / in-app web browser / unfiltered web content | `No` | The app has no WebView browser and no user-entered URLs. Tapping “Apply” opens curated official application URLs with Android `ACTION_VIEW` in the device's external browser app. |
| In-app purchases / digital goods purchases | `No` | No billing library, checkout, subscription, or payment step. |
| Location sharing with other users | `No` | No location permission or location sharing. |
| Online personal-information sharing with other users | `No` | No backend account, no analytics, and no data transmitted by the app. |

- Expected outcome: low/all-ages rating (typically Everyone / PEGI 3 / USK 0 in
  most regions), assigned automatically by IARC. Always submit the questionnaire
  and review the actual ratings IARC returns.

### Target audience and content
- **Confirmed owner selection (28 Dec 2026): `16–17` and `18 and over` (16+).**
  Do **not** select `13–15` or any under-16 group. This reflects the app's focus
  on university scholarships, fellowships and leadership engagements, and avoids
  Google's caution that “Ages 13–15” may be considered children in some locales
  (which can trigger child-directed/Families policy checks).
- **Appeal to children:** No (content is institutional/educational; no cartoon
  characters, toys, or child-oriented games).
- **Appeal to children:** No (content is institutional/educational).

### Financial features declaration (**required for every app**, even with none)
Google Play has required this declaration for **every app on the account** since
30 October 2025, even if the app contains no financial features.
- Open **App content → Financial features** (or from Dashboard's Set up your app).
- Select **`None`** / **“My app does not contain any financial features”** (wording
  varies by console version; do **not** tick Banking, Loans, Payments/Wallets,
  Money transfers, Microfinance, Buy-now-pay-later, Cryptocurrency, Crowdfunding,
  Trading, Insurance or EWA).
- Basis: enrollment is an email request with no fee; no payments, wallets, loans
  or financial transactions exist in the app.

### News apps / COVID-19 / Government / Health / Other cards (only if shown)
- **News app:** `No`
- **COVID-19 contact tracing or status app:** `No` (if card is shown)
- **Government app:** `No` (if card is shown — DEKIMU Space Organization is a
  non-governmental organization)
- **Health app:** `No` (if card is shown)
- **Advertising ID / ads dependencies** (under Policy declarations): the app uses
  no `AD_ID` permission and no ad SDK, so declare no advertising ID usage if asked.

## 4. Data safety (`App content → Data safety`)

Full details are in `store/data-safety.md`. Summary:
1. **Data collection and security → “Does your app collect or share any of the
   required user data types?”**: `No`.
2. **Privacy policy URL**: paste the public HTTPS URL.
3. **Data deletion / account creation**: app does not allow creation of an online
   account and collects no user data; no deletion URL exists or is needed. (Local
   app data is removed by Android “Clear storage” or uninstalling the app; the
   privacy policy states this.)
4. **Independent security review**: `No` (none performed).
5. Click **Save** and **Submit** on the review summary so the Data safety section
   status turns complete.

## 5. Internal testing release (`Testing` → `Internal testing`)

1. **Testers tab:** create a list (e.g. `DEKIMU internal testers`) with Gmail /
   Google Workspace addresses of your testers. Save. Copy the **opt-in URL**
   later and open it on each tester's Android device signed into that Google
   account.
2. **Create new release** (choose Play App Signing when prompted):
   - App signing key: choose Google's recommended **Generate and use a new app
     signing key (Play App Signing)** — standard and simplest. Your local
     `dekimu-upload` key remains only your *upload* key.
   - Upload `app/build/outputs/bundle/release/app-release.aab`.
   - Release name: `1.0.0 (1)`
   - Release notes (en-US, ≤500 chars per locale):
     ```
     Initial DEKIMU SCHOLAR release: browse scholarships, fellowships and leadership opportunities offline, explore DEKIMU's story and gallery, and send enrollment requests by email with no fees or payment steps.
     ```
3. **Review release**:
   - Confirm there are **no errors** on the bundle (only warnings at most). If Play
     flags `versionCode` conflict, the AAB was already uploaded; increment
     `versionCode` in `app/build.gradle.kts` and rebuild.
   - Roll out to **Internal testing**.
4. Check **Pre-launch report** once it finishes: review crashes/ANRs, performance,
   accessibility warnings and device compatibility screenshots. Fix any real
   crashes before moving further.

## 6. Closed testing and production gate (verify your account type)

- **Organization Play accounts:** not subject to the new-personal-account closed
  testing duration gate, but still require verified organization identity/D-U-N-S
  and normal review.
- **Your account — Personal account created after 13 November 2023:** Google
  requires a closed test with **at least 12 testers** who remain **opted in
  continuously for 14 days** before you can apply for **Production access**.
  Confirm the exact counter in Play Console → Testing → Closed testing →
  Production access
  (Google's policy page: <https://support.google.com/googleplay/android-developer/answer/14151465>).
  - To satisfy the requirement cleanly: create a **Closed testing → Alpha** track,
    upload the same or fixed AAB (bump `versionCode` for each new upload), add a
    closed tester list with **more than 12 real users (aim for 15–20 to have
    buffer for drop-offs)**, publish the closed track after review, and have each
    tester accept via the opt-in link and keep the app installed/opted-in for the
    full 14 days.
  - Do not use fake/tester-farm accounts; Google rejects coordinated fake testing.
- Before applying for production, also prepare real tester engagement feedback
  summary (what testers tried, what you fixed) for the production access form.

## 7. Post-upload key safety

- Play re-signs your app with Google's **app signing key**. Your upload key only
  proves upload authenticity to Google.
- Keep `app/upload-keystore.jks` and `keystore.properties` in at least two secure
  offline/password-manager backups. Losing the upload key requires a Play Console
  support reset; losing both keys without backup blocks updates.
- Never email the `.jks` or password, and never commit them to a public Git repo.
