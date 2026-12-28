# Managing Director portal

## Screen and navigation

- `ManagingDirectorFragment`
- `app/src/main/res/layout/fragment_managing_director.xml`
- nav destination `nav_managing_director`
- Home entry `btnManagingDirector`
- Separate from public screens; the portal is an operational surface, not public content.

## Access control

- Release builds require a secure device screen lock and device-credential confirmation before the portal is shown.
- Debug builds bypass the local gate so the offline interface can be inspected during development; the screen states this explicitly.
- The public Scholarships Hub no longer exposes an Admin Portal button, add-draft FAB or direct navigation action. Opportunity administration is reachable through the Managing Director portal only.
- The gate is device-level protection only. Production still needs server-side authentication, role-based authorization, revocation, shared audit retention and separation of duties.

## Operations

- Scholarship/opportunity data admin → `nav_admin_opportunities`
- Founder editorial → `nav_founder`
- Chapters → `nav_chapter`
- Public Gallery preview → `nav_gallery`
- Photo library and approval workflow → `nav_photo_library`

The dashboard shows pending-review and published photograph counts plus recent local audit activity.

## Photo library

See `docs/PHOTO_LIBRARY_WORKFLOW.md` for statuses, consent/identity checks, seed upgrades and production gaps.

Authorized local operations:

- import/upload, replace, edit, preview and delete;
- submit for review, approve, reject, publish, archive/unpublish and restore;
- reorder records;
- inspect audit history;
- filter by status and search.

Approve and publish require explicit publication consent and identity/caption confirmation. Seeded project photographs are published for continuity but remain flagged until reviewed.

## Corrected photo brief

- Home features the supplied Prof. P. L. O. Lumumba photograph (image4) with its book/office branding kept visible.
- The institutional strip uses the supplied Cuba, Vice Chancellor, Senior Counsel and unconfirmed office photograph (image5).
- The public Gallery contains published local records for images 1–5 and 7–10 with the corrected captions.
- Ahlam Mohammad uses image6 in the leadership profile with the supplied name and roles only.
- No biography, dates, awards, contact details or unconfirmed event descriptions were added.

## Supplied person details

Ahlam Mohammad:

- Academics Secretary MMKUSA
- Chairlady Muslims Association MKU
- supplied poster photograph used in the leadership profile card
- no biography, dates, achievements or contact details invented

## Guidelines for future photographs

- Leave out or replace any session not approved for app use.
- Replace approved images locally; no Unsplash/stock/AI/fake or Google Photos source links.
- Place approved images in `app/src/main/res/drawable-nodpi/` with lowercase filenames.
- Reference `@drawable/name`; use `contentDescription` and an appropriate `scaleType`.
- Record source/licence in `docs/IMAGE_SOURCES.md`.
- For uploaded photographs, use the photo-library review workflow instead of adding an unreviewed drawable directly.
