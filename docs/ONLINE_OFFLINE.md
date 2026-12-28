# DEKIMU SCHOLAR — online/offline behavior

## Principle

The local Room database is the source of truth for the UI. Every screen reads
local data first, so the app remains usable without a connection. The network is
only used to refresh the opportunity cache when a real API is configured.

## Connectivity

- `NetworkMonitor` watches validated internet connectivity with
  `ConnectivityManager`.
- `ACCESS_NETWORK_STATE` is declared in the manifest.
- Offline, syncing and failed-refresh states appear in a compact status strip
  under the toolbar.
- Debug builds also show a status strip when no API is configured. Release
  builds stay quiet in that case and continue using the saved snapshot.

## Configuring online refresh

There is no invented endpoint in the repository. Supply a real HTTPS API base
URL at build time:

```powershell
.\gradlew assembleDebug -PDEKIMU_API_BASE_URL=https://api.example.org/v1
```

The same property can be set in CI or in `gradle.properties`. An empty value is
the default and disables remote refresh. A non-HTTPS value is also treated as
not configured; the app never falls back to cleartext synchronization.

## Opportunities contract

```http
GET {baseUrl}/scholarships
Accept: application/json
```

The body may be a JSON array:

```json
[
  {
    "id": "opp-001",
    "title": "Example scholarship",
    "institution": "Example University",
    "degreeLevel": "Undergraduate",
    "deadline": "2026-06-30",
    "applyUrl": "https://example.org/apply",
    "description": "Description supplied by DEKIMU.",
    "location": "Kenya",
    "mastercardFoundation": false,
    "category": "Africa",
    "eligibility": "Eligibility supplied by DEKIMU.",
    "field": "Any",
    "funding": "Full",
    "opportunityType": "Scholarship",
    "tags": "undergraduate",
    "addedAt": "03 Dec 2026, 10:00",
    "featured": false,
    "published": true,
    "archived": false,
    "closedOverride": false
  }
]
```

or an object with an `items` array:

```json
{ "items": [ ... ] }
```

Only `id` and `title` are required. Invalid items are skipped. The client uses
HTTPS, connect/read timeouts, a response-size cap and no cleartext traffic.

## Merge rules

- A valid remote item is upserted into Room.
- The local bookmark, archive and closed-override flags are preserved.
- A failed or empty response does not delete local content.
- Items absent from a remote response are not automatically removed.
- The "Last updated" label reflects the last local cache write, not a claim that
  cached data is live.

## Scope

Implemented now: opportunity/scholarship cache refresh and connectivity UI.

Still local-only until real APIs and authorization exist:

- login and account creation;
- enrollment submission (currently opens the device email app);
- practice/progress sync;
- photo-library approval and audit sync;
- notifications, certificates and cross-device conflict resolution.
