# Polish audit

## Completed in this pass

- RTL symmetry restored for padded Home elements.
- Added missing `paddingEnd`, `paddingStart`, symmetric `0dp`, and gallery padding.
- Minimum text size raised from 10sp to 11sp in scholarship/detail surfaces.
- Adaptive launcher icons now include `monochrome`.
- Removed redundant activity label.
- Added manifest tools API annotations for safe modern attributes.
- Replaced broad `notifyDataSetChanged` usage in `AdminOpportunitiesAdapter`, `NotesAdapter`, `ScholarshipsAdapter`, and `AdminOpportunitiesFragment` with targeted range notifications.
- Kept light professional palette, name plate, logo, accessibility text, 48dp targets.

## Verified

- `assembleDebug`: BUILD SUCCESSFUL.
- `lintDebug`: BUILD SUCCESSFUL.
- Lint warnings reduced from 420 to 403 in this pass; warnings remain and are not hidden.

## Remaining warnings / honest limits

- `HardcodedText`: many layout strings are not yet extracted to `strings.xml`; app-critical strings are improving incrementally.
- `UnusedResources`: legacy/local assets retained; not production-clean yet.
- `SetTextI18n`, `DefaultLocale`, `Overdraw`, `IconLocation`, `GradleDependency`, `UseTomlInstead`, `OldTargetApi`, `TooManyViews`, etc. remain.
- Densityless authentic photo drawables are intentional for now; production should provide density buckets or `drawable-nodpi` review.
- No fake perfection claim. Need real TalkBack, 200% text, contrast, RTL, multi-device, screenshot review, and release testing.
