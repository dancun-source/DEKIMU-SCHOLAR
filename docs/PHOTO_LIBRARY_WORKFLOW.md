# Photo library workflow

The public Gallery is backed by a local, offline-first photograph library. A photograph can exist in the library without appearing publicly.

## Public / private boundary

- Public screens read only `PUBLISHED` records from `PhotoRepository.getPublishedGalleryItems()`.
- The Gallery shows a local “Library last updated” timestamp derived from published records; it does not imply live server content.
- Uploaded files are copied into app-private storage; the original is preserved and a display derivative is generated.
- Bundled project photographs remain local drawables and are never fetched from Google Photos, Unsplash or another network source.
- The Managing Director photo library is a separate management surface; it is not public content.
- Deleting a photograph removes its app-private files and per-photo audits, then leaves one library-level deletion audit.

## Statuses

| Status | Meaning |
| --- | --- |
| `DRAFT` | Imported or replaced; not submitted for review. |
| `PENDING_REVIEW` | Submitted for Managing Director review. |
| `APPROVED` | Approved but not yet public. |
| `PUBLISHED` | Visible in the public Gallery. |
| `REJECTED` | Rejected during review; may be edited and resubmitted. |
| `ARCHIVED` | Removed from public display without deleting the record. |

## Operations available in the local portal

- Import/upload a local JPEG, PNG or WebP image.
- Replace the image on an existing record; replacement restarts the record at `DRAFT`.
- Edit title, caption, alt text, category, placement and reviewer confirmations.
- Submit for review; title and alt text are required.
- Approve, reject with an optional reason, publish, archive/unpublish and restore.
- Reorder records in the management list.
- Preview the image, inspect its audit history and delete it with confirmation.
- Filter by status and search title/caption.

## Consent and identity checks

Approve and publish require both confirmations to be checked in **Edit details**:

1. publication consent has been confirmed; and
2. identity/caption accuracy has been confirmed.

If either is missing, the action is blocked and the edit dialog opens. Seeded project photographs are published for continuity but remain flagged until a reviewer confirms consent and identity/caption accuracy.

## Seed upgrades

- Bundled seed content uses `seed_version` in the `dekimu_photo_library` preferences.
- Version 2 applies the corrected photo placement brief: existing bundled records are recaptioned in place and the supplied Uganda, visitors' book, public-speaking and school-outreach photographs are added.
- Existing status, ordering, reviewer confirmations and staff-replaced images are preserved.
- Fresh installs receive the full seed set once.

## Managing Director access

- Release builds require a secure device credential before the portal is shown.
- Debug builds bypass this local gate so the offline interface can be inspected.
- This is a device-level gate, not production role-based authorization or a shared audit backend.

## Production gaps

The local library is a functional offline framework, not a production Digital Asset Management system. Before production:

- add server-side authentication, role permissions and revocation;
- persist approvals, consent and audit history on a server with access controls;
- add malware/type/size validation at the server boundary;
- add content provenance, retention, takedown and rights-expiry policies;
- add real notification and review queues;
- verify TalkBack, large text, RTL, contrast and multi-device layouts for every management action;
- add backup/export policy and encrypted storage where required.
