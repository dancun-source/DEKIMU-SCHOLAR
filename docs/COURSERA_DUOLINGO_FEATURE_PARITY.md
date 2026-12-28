# Coursera + Duolingo feature-parity audit

This is a **pattern inventory**, not a claim to copy Coursera/Duolingo or to have their course content. No proprietary assets, logos, screenshots, course videos, badges, achievements, certificates, or invented records are added. DEKIMU content is used only where supplied.

## Sources consulted

- Coursera Google Play listing: https://play.google.com/store/apps/details?id=org.coursera.android
- Coursera App Store listing: https://apps.apple.com/us/app/coursera-grow-your-career/id736535961
- Coursera mobile app help: https://www.classcentral.com/help/coursera-mobile-app
- Coursera offline downloads guide: https://www.mobileappdaily.com/product-review/coursera-app-review
- Coursera-style mobile course app design: https://www.techinterview.org/post/3233475357/mobile-system-design-online-course-app/
- Duolingo gamification case study: https://www.trophy.so/blog/duolingo-gamification-case-study
- Duolingo frontend prediction / offline progress: https://blog.duolingo.com/frontend-prediction
- Duolingo achievements overview: https://duolingoguides.com/duolingo-achievements
- Quizlet spaced-repetition behavior: https://longtermemory.com/b/does-quizlet-have-spaced-repetition
- Anki active recall + spaced repetition: https://docs.ankiweb.net/manual/background
- AnkiDroid / Anki app patterns: https://docs.ankiweb.net/
- Khan Academy mastery learning: https://www.khanacademy.org/khan-for-educators/khan-for-educators-advanced-course/x2e5750eab575b791:khan-for-educators-advanced/x2e5750eab575b791:using-ka-reports-to-personalize-learning/a/review-student-progress-toward-mastery-a9

## What Coursera-style apps need

| Feature | Need | DEKIMU SCHOLAR status |
|---|---|---|
| Account | Sign up / login / restore session | `AuthFragment` validated offline UI; honest backend-required messaging, no fake account or stored credentials |
| Discover | Search, filters, categories, personalized suggestions | Opportunities search/filters and category chips; Learn is intentionally blank for owner content |
| Catalog | Courses, programs, specializations, professional certificates, degrees, guided projects | Program catalogue + opportunities framework; no invented courses |
| Course page | Overview, outcomes, syllabus, instructors, weeks, schedule, ratings, enrollment | Program detail dialog; no invented instructors/ratings |
| Enrollment | Start/enroll, saved enrollment, membership | Email-based enrollment request; no fee or payment UI |
| Materials | Video, audio, readings, downloads, PDFs, subtitles | Local DEKIMU resources + authentic photos; no invented video/audio; external source links only when supplied |
| Video | Playback speed, resume, previous/next, subtitles, offline download | Not implemented; no supplied video; `Offline-first` framework exists |
| Quizzes | Multi-choice/fill/code, auto-grade, explanation, retries, best score | Not implemented; no fake quiz content |
| Assignments | Submit, rubric, feedback, grade, due date | Not implemented; no invented grading backend |
| Peer review | Submit/review others, feedback | Not implemented; no invented reviewers |
| Community | Forums, Q&A, discussions, friends, chapters | Chapters + contact; no fake forums |
| Progress | Resume, percent complete, grades, history, daily progress | Local `LearningProgressStore`; scholarship saved/offline; no server progress sync |
| Sync | Cross-device, optimistic update, conflict handling | Room cache + `NetworkMonitor` + `ContentSyncManager`; remote refresh activates only when `DEKIMU_API_BASE_URL` is configured and endpoint is reachable |
| Offline | Downloads, offline quizzes, offline resume, sync when online | Offline-first scholarships/content/photos; cached Room data remains available offline; no fake live sync or downloaded video |
| Notifications | Learning reminders, due dates, announcements | Framework only; no notification backend |
| Notes | Personal notes, search, organize | Not implemented; Learn is intentionally blank for the owner to add content |
| Credentials | Certificates, course completion, verification | Not implemented; no invented certificates |
| Career | Skills, job-ready paths, recommendations | Opportunities + leadership/academic framing; no invented job outcomes |
| AI Coach | Tutor, summaries, practice hints | Not implemented; no fake AI tutor |
| Accessibility | RTL, 48dp, content descriptions, contrast, adjustResize | Applied to app chrome; audit continuing |

## What Duolingo-style apps need

| Feature | Need | DEKIMU SCHOLAR status |
|---|---|---|
| Core loop | Short lesson → feedback → next lesson | Not implemented; no invented lesson content |
| Practice | Review, practice again, mistakes practice | `PracticeFragment` shows only the DEKIMU practice streak; no invented lesson content |
| Spaced repetition | Review due items | Not implemented; no invented scheduling |
| Streak | Consecutive active days, last active, repair/freeze | `LearningProgressStore.streak`; no fake freeze/repair |
| Daily goal | 10/20/50 XP target, customizable | Removed at the user's request; no daily-goal UI or copy |
| XP | Common progress currency | Removed at the user's request; no XP UI or copy |
| Hearts/lives | Limited attempts + replenishment | Not implemented |
| Leagues | Weekly cohort leaderboard, promotion/demotion | Not implemented; no fake users/social graph |
| Achievements | Personal records, awards, badges | Not implemented; no invented badge names |
| Friends/social | Friend streaks, challenges, sharing | Not implemented |
| Stories/content types | Reading/listening/speaking practice | Founder/learning content framework; no invented stories |
| Offline | Local lessons, sync progress | Local storage; no fake offline sync backend |
| Profile | Stats, history, badges, settings | Profile + Practice; no invented stats |
| Notifications | Daily reminders, streak | Framework only |

## Applied now

- **Coursera side**: preserve DEKIMU learning structure, program catalogue, chapters, founder story, scholarships/opportunities, offline-first Room snapshot, profile/auth/enrollment/contact/FAQ/admin. Learn itself is intentionally blank for the owner to edit.
- **Duolingo side**: local `LearningProgressStore` streak only; `PracticeFragment` shows the DEKIMU practice streak; profile entry `cardProfilePractice`; nav `nav_practice`. XP, daily goals and mistake review were removed.
- **No fake data**: stats start at 0; no invented courses, users, leaderboards, badges, certificates, ventures, founder facts, scholarship fields, or reviews.

## Honest gaps before a production "expensive" release

1. Real account/backend + secure token storage.
2. Content pipeline for courses/lessons/quizzes/assignments with real DEKIMU material.
3. Video/audio hosting, subtitles, downloads, resume, sync conflicts.
4. Peer review, discussions, notifications.
5. Certificates/verification policy.
6. Spaced repetition and mistake review content.
7. Leagues/leaderboards only if social/privacy policy allows.
8. Analytics, crash reporting, testing, release signing, privacy/terms, store listing.
