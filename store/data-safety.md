# Play Console — Data safety draft

This draft matches the current app: no account backend, no analytics, no ads,
and no personal data transmitted to DEKIMU servers.

## Does the app collect or share required user data types?

**No.**

- No account is created.
- Login fields are validated locally and are not stored or sent.
- Enrollment opens the user's email app; the app does not transmit the form.
- Bookmarks, archive choices, practice streak and photo-library metadata stay in
  the local Room database.
- Photographs selected through the optional Managing Director tools are copied
  into app-private storage. They are not uploaded to DEKIMU servers.
- If `DEKIMU_API_BASE_URL` is configured, the app only GETs public opportunity
  content over HTTPS. It sends no personal data.
- No analytics, advertising, crash-reporting SDK, or tracking SDK is included.

## Play Console click-path notes

- Play Console → App content → Data safety → Start.
- Question **“Does your app collect or share any of the required user data types?”**:
  answer **No**. This is consistent with the privacy policy, which must be
  hosted at a public HTTPS URL and linked both here (if prompted) and in the Main
  store listing. Even apps that collect no data must complete this form and
  provide a privacy policy URL.
- When **No** is selected, Play skips per-data-type categories, purposes and
  in-transit encryption checkboxes.
- If Play still shows optional questions:
  - **Data deletion / account deletion URL**: this app creates no server-side
    account and collects no personal data. If the form offers “My app does not
    allow users to create an account”, choose it. Do not invent a deletion URL.
  - **Independent security review**: answer **No** unless DEKIMU has actually
    commissioned and completed an independent security audit.
- If live accounts, analytics, server enrollment, cloud progress sync or remote
  photo-library sync are added later, update the privacy policy first and then
  revise this form before releasing that build.

## Security practices

- Data is not transmitted by the app in the current build.
- If online opportunity sync is enabled, it is HTTPS-only with cleartext blocked.
- Local data can be removed by clearing app storage or uninstalling the app.
- No data deletion request workflow is needed because no server-side user data
  exists.

## Ads and purchases

- Contains ads: **No**
- In-app purchases: **No**
- User-generated content: **No**
- News app: **No**
- Government app: **No**
- Financial features: **No**
- Health features: **No**

## App access

- Public app content is available without an account.
- The Managing Director portal is an optional local administration area protected
  by the device screen lock. It is not required to review the public app.
- Reviewers can access Home, Learn, Opportunities, Explore and Profile directly.

## Target audience

Recommended: **13 years and older**. The app is an educational/opportunity
resource and is not directed to children under 13.

## Content rating notes

- Educational content
- External links to official scholarship and organization websites
- No violence, sexual content, gambling, controlled substances, or user chat

## Re-check before publishing

Update this form if any of the following are added:

- real login or account creation
- enrollment records sent to a server
- analytics, crash reporting or advertising
- cloud sync for progress, bookmarks or the photo library
- access to device photos, contacts, location or notifications
