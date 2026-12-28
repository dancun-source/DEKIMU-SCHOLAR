# Image sources

## Removed non-DEKIMU hero asset (removed 28 December 2026)

- `leadership_annapolis_graduation.jpg` was a Wikimedia Commons photo (`File:AnnapolisGraduation.jpg`) of the 2005 U.S. Naval Academy graduation, photographer U.S. Navy Photographer's Mate 2nd Class Daniel J. McLain, public domain in the United States.
- It is **not a DEKIMU photograph** and was previously used on Home with a “DEKIMU leadership and community” description. It has been **removed from the app** so it cannot be mistaken for a DEKIMU event.
- Home's hero banner now uses authentic bundled DEKIMU photography, `@drawable/dekimu_gallery_01` (“DEKIMU Gallery — Leadership”).

## `app/src/main/res/drawable/dekimu_logo.jpg` + launcher icons

- **Source**: `https://splendorous-yeot-0bec1c.netlify.app/DEKIMU%20LOGO.jpg.jpg`
- **Description**: DEKIMU SPACE ORGANIZATION's own logo from the supplied DEKIMU site.
- **Original size**: 1120 × 1120 JPEG.
- **App usage**: bundled locally as `@drawable/dekimu_logo`, app toolbar logo, and Android launcher `ic_launcher` / `ic_launcher_round` at mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi; adaptive icon background white + foreground logo; no external in-app link.
- No third-party logo added.

## Corrected DEKIMU photo placement brief

- **Source**: `Dekimu_Scholar_Corrected_Photo_Placement_Brief.docx`, supplied by the user. A local working copy was pulled from the device WhatsApp documents folder and the ten embedded images were extracted to `docs/brief_assets/`.
- **Bundle**: copied locally into `app/src/main/res/drawable-nodpi/`; no Google Photos URL is used as an in-app image source or required external link.
- **Licence/ownership**: supplied DEKIMU project material. No stock, Unsplash or fake photographs are used for these records; the separately referenced Chapters/community and About context images come from the sources listed below and are credited on screen.
- **Caption source**: the corrected brief. Captions for unconfirmed identities/events are deliberately neutral and say so.

| Brief image | Bundled resource | Source caption / usage |
| --- | --- | --- |
| image1 | `dekimu_session_01.jpg` | Engagement with Her Excellency, the Ambassador of Cuba. |
| image2 | `dekimu_session_02.jpg` | Meeting with Vice Chancellor Prof. Chris of East Africa University. |
| image3 | `dekimu_session_03.jpg` | Engagement with Senior Counsel Dr. Muthomi Thiankolu. |
| image4 | `dekimu_session_04.jpg` | Engagement with Prof. P. L. O. Lumumba. Home featured card; the supplied book/office branding is kept visible with `fitCenter`. |
| image5 | `dekimu_session_05.jpg` | Institutional engagement. No identity or event is assigned; caption states details are unconfirmed. |
| image6 | `ahlam_mohammad_profile.jpg` | Ahlam Mohammad poster. Leadership profile card only. |
| image7 | `dekimu_uganda_session.jpg` | Group photograph with the Ugandan flag. Event details are not confirmed. |
| image8 | `dekimu_visitors_book.jpg` | Visitors' book. Identity and event are not confirmed. |
| image9 | `dekimu_public_speaking.jpg` | Public speaking engagement. Identity and event details are not confirmed. |
| image10 | `dekimu_school_outreach.jpg` | School outreach photograph. School name and event details are not confirmed. |

- The earlier brief `Dekimu_Scholar_Image_Reference_Brief-1.docx` (40 KB) contained no `word/media`; it is not the source of these bundled images.
- The old `photos.app.goo.gl` album is not referenced in app source.
- `ahlam_mohammad_profile.jpg` is cropped from supplied image6 to retain the photograph only and remove the poster wording, as requested. The uncropped source remains at `docs/brief_assets/image6.jpg`.

## Referenced context images

- `app/src/main/res/drawable-nodpi/chapter_community_external.jpg`
  - **Source page**: https://timetoplay.com/2016/12/30/what-do-our-people-need-a-sense-of-community-and-belonging/
  - **Source image**: https://timetoplay.com/wp-content/uploads/2016/12/community.jpg
  - **Original size**: 1200 × 1146 JPEG.
  - **Usage**: Chapters/community card and chapter screen. The on-screen caption reads: “Community image: timetoplay.com. Not a DEKIMU photograph.”
  - **Rights**: supplied by the user as the requested reference; rights remain with the original publisher. It is not presented as DEKIMU event evidence or as an identified DEKIMU person.
- `app/src/main/res/drawable-nodpi/about_dekimu_context.jpg`
  - **Source page**: https://www.magnific.com/free-photos-vectors/about-us-banner
  - **Source image**: https://img.magnific.com/free-photo/about-as-service-contact-information-concept_53876-138509.jpg
  - **Original size**: 740 × 508 JPEG.
  - **Usage**: About DEKIMU context image. The on-screen caption reads: “Context image from Magnific. Not a DEKIMU photograph.”
  - **Rights**: supplied by the user as the requested reference; rights remain with Magnific and the original creator. It is not presented as DEKIMU event evidence.
- Both context images are bundled locally; the app does not fetch them at runtime.

## DEKIMU photographs

Authentic DEKIMU photographs are bundled locally under `app/src/main/res/drawable/`, e.g. `dekimu_hero_leadership*.jpg`, `dekimu_visitors_book.jpg`, `dekimu_learning_session_01.jpg`, `dekimu_chapter_community_01.jpg`, `dekimu_gallery_01..04.jpg`. The Founder's Story hero and secondary image, and the Home founder card, use `dekimu_visitors_book.jpg`. No Unsplash, AI-generated, fake, or Google Photos source links are used; the two referenced context images above are the only non-DEKIMU visuals.
