# DEKIMU SCHOLAR — Play Store listing copy

## App name

DEKIMU SCHOLAR

## Short description (max 80 characters)

Scholarships and leadership opportunities for Africa's next generation.

## Full description

DEKIMU SCHOLAR is the mobile hub for DEKIMU Space Organization.

Browse scholarships, fellowships, university opportunities and leadership programmes. Save opportunities, follow deadlines, and open the official application pages.

Explore DEKIMU's story, institutional engagements, chapters, gallery and leadership work. Enrollment requests are sent directly to the DEKIMU team by email. There is no enrollment fee and no payment step.

The app is offline-first: saved opportunities and DEKIMU content remain available without internet. When DEKIMU publishes live content, the app refreshes over HTTPS and keeps your saved items.

DEKIMU SCHOLAR is free to use.

## Category

Education

## Tags

Education, Scholarships, Leadership

## Contact details

- Email: `info@dekimu.org` (public on Play, required)
- Phone: optional and public on Play. Leave blank unless you want a number
  published, and enter one number per field (e.g. `0706 822 796` — not the two
  numbers separated by `/`).
- Website: leave blank until DEKIMU provides a real public URL — do not invent one.
- Privacy policy (public HTTPS, live on GitHub Pages):
  `https://dancun-source.github.io/dekimu-scholar-privacy/`
  Paste this exact URL into both the store listing and Data safety. Required even
  though the app collects no data. Source: `store/privacy-policy.html`, published
  as `index.html` in `dancun-source/dekimu-scholar-privacy`.

## Graphic assets in this folder

Verified PNG headers (see `scripts/verify-store-assets.py`):

- `icon-512.png` — 512 × 512, 32-bit PNG with alpha (`colorType=6`), 149.8 KB,
  full square corners (no pre-applied rounded mask). Play adds rounding itself.
- `feature-graphic-1024x500.png` — 1024 × 500, **24-bit RGB PNG without alpha**
  (`colorType=2`), 33 KB. Regenerated on 28 Dec 2026 by
  `scripts/generate-feature-graphic.py` with clean margins and without “Free to
  use” (Play graphic guidelines advise avoiding price/promotional words such as
  “Free” on graphics).
  - Alt text (124 chars, max 140):
    `DEKIMU SCHOLAR cover graphic listing scholarships, fellowships, leadership opportunities, offline access and official links.`
- `screenshots/` — real signed-release phone captures. Four current screens are
  ready now, all 1080 × 1920 **24-bit PNG without alpha** (`colorType=2`):
  `02-opportunities.png`, `03-scholarships.png`, `04-explore.png`, `05-about.png`.
  Play requires at least 2 screenshots and recommends 4+ at ≥1080 px for larger
  formats. Per-file alt text is listed in `store/screenshots/README.md`.
  `01-home.png` from 06 Dec was moved to `.artifacts/screenshots-legacy/` because
  Home's hero image and intro copy have changed; recapture when a device is
  connected with `scripts/capture-play-screenshots.ps1 -InstallRelease`.

## Play Console form answers

See `store/PLAY_CONSOLE_FORM_ANSWERS.md` for every declaration card, content
rating answers, App access text, alt texts, Data safety steps, and the Financial
features declaration (required for every app even when the answer is “None”).
