# Photo sessions and corrected placements

Source of truth: `Dekimu_Scholar_Corrected_Photo_Placement_Brief.docx`, supplied by the user. The corrected brief contains the ten embedded photographs and their supplied captions/placements. Extracted copies are in `docs/brief_assets/image1.jpg`–`image10.jpg`.

The earlier 40 KB `Dekimu_Scholar_Image_Reference_Brief-1.docx` contained no `word/media`; it is not the source of the bundled photographs.

## Resource mapping

| Brief image | Bundled resource | Caption / placement |
| --- | --- | --- |
| image1 | `dekimu_session_01.jpg` | Engagement with Her Excellency, the Ambassador of Cuba. |
| image2 | `dekimu_session_02.jpg` | Meeting with Vice Chancellor Prof. Chris of East Africa University. |
| image3 | `dekimu_session_03.jpg` | Engagement with Senior Counsel Dr. Muthomi Thiankolu. |
| image4 | `dekimu_session_04.jpg` | Engagement with Prof. P. L. O. Lumumba. Featured strategic placement; preserve the visible book and office branding. |
| image5 | `dekimu_session_05.jpg` | Institutional engagement. Office engagement photograph; identities and event details are not confirmed. |
| image6 | `ahlam_mohammad_profile.jpg` | Supplied portrait cropped from the Ahlam Mohammad poster so the photograph remains without poster wording. Leadership profile image only. |
| image7 | `dekimu_uganda_session.jpg` | Group photograph with the Ugandan flag. Event details are not confirmed. |
| image8 | `dekimu_visitors_book.jpg` | Visitors' book. Identity and event are not confirmed. |
| image9 | `dekimu_public_speaking.jpg` | Public speaking engagement. Identity and event details are not confirmed. |
| image10 | `dekimu_school_outreach.jpg` | School outreach photograph. School name and event details are not confirmed. |

## Public placement

- **Home**: full-width featured card for Prof. P. L. O. Lumumba (image4), followed by the swipeable Cuba, Vice Chancellor, Senior Counsel and institutional-engagement cards. Image4 uses `fitCenter` so the supplied book/office branding remains visible.
- **Founder's Story**: the hero/first-page image, the secondary image, and the Home founder card use the supplied visitors' book photograph (image8). The separately supplied portrait brief is no longer displayed.
- **Gallery**: published local records for images 1–5 and 7–10, with the corrected captions. Image6 is not placed in the general gallery; it is used in the leadership profile.
- **Explore leadership list and Chapter leadership section**: Ahlam Mohammad's profile card uses only the supplied image6 portrait. Association wording and poster text have been removed at the user's request; no biography, dates, awards, achievements or contact details are added.
- **Photo library**: the same records are editable by authorized staff. Only `PUBLISHED` records appear in the public Gallery.

## Rules

- Authentic supplied photographs for DEKIMU people/events; no Unsplash, AI-generated, stock or fake images. The only exceptions are the two user-referenced context images (Chapters from timetoplay.com and About from Magnific), which stay clearly labelled as non-DEKIMU context.
- No Google Photos URL is used as an in-app image source.
- Do not invent names, school names, event titles, dates or achievements for images 5 and 7–10.
- Keep the Ahlam Mohammad card limited to the supplied portrait image, with no association wording or poster text.
- Keep the Chapters/community image credited to timetoplay.com and never present it as a DEKIMU photograph or identified person.
- Keep the About context image credited to Magnific and never present it as a DEKIMU photograph.
- Keep image4's book/office branding visible in the featured treatment.
- Record any future replacement or new session in `docs/IMAGE_SOURCES.md` and `docs/PHOTO_LIBRARY_WORKFLOW.md`.

## Replace or add a session

1. Place the approved file in `app/src/main/res/drawable-nodpi/` using a lowercase `a-z0-9_` filename.
2. Reference it with `@drawable/name` or add it as a bundled seed record in `PhotoRepository`.
3. Add a factual caption and alt text. State when identity/event details are unconfirmed.
4. Record the source/owner/licence in `docs/IMAGE_SOURCES.md`.
5. Rebuild, review the public placement, and run the photo-library consent/identity checks before publishing.
