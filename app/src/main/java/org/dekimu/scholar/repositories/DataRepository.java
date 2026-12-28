package org.dekimu.scholar.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import org.dekimu.scholar.R;
import org.dekimu.scholar.data.DekimuDatabase;
import org.dekimu.scholar.data.ScholarshipDao;
import org.dekimu.scholar.data.ScholarshipEntity;
import org.dekimu.scholar.models.CatalogueItem;
import org.dekimu.scholar.models.Chapter;
import org.dekimu.scholar.models.ChapterEventItem;
import org.dekimu.scholar.models.FaqItem;
import org.dekimu.scholar.models.FounderSection;
import org.dekimu.scholar.models.GalleryItem;
import org.dekimu.scholar.models.LeadershipMember;
import org.dekimu.scholar.models.OpportunityCategory;
import org.dekimu.scholar.models.PillarItem;
import org.dekimu.scholar.models.ScholarshipItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DataRepository implements OpportunityDataSource {

    private static DataRepository instance;

    private final Context appContext;
    private final ScholarshipDao scholarshipDao;
    private final SharedPreferences syncPreferences;

    /** Must be called once from MainActivity before fragments access the repository. */
    public static synchronized DataRepository getInstance(Context context) {
        if (instance == null) {
            instance = new DataRepository(context);
        }
        return instance;
    }

    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DataRepository.init(context) has not been called");
        }
        return instance;
    }

    private DataRepository(Context context) {
        appContext = context.getApplicationContext();
        scholarshipDao = DekimuDatabase.getInstance(appContext).scholarshipDao();
        syncPreferences = appContext.getSharedPreferences("dekimu_sync", Context.MODE_PRIVATE);
        seedOfflineSnapshotIfNeeded();
    }

    private void seedOfflineSnapshotIfNeeded() {
        if (scholarshipDao.count() == 0) {
            List<ScholarshipEntity> seed = new ArrayList<>();
            for (ScholarshipItem item : buildSeedScholarships()) {
                seed.add(toEntity(item));
            }
            scholarshipDao.insertAll(seed);
            touchLastUpdated();
        }
    }

    public String getLastUpdated() {
        return syncPreferences.getString("opportunities_last_updated", "Not available");
    }

    private void touchLastUpdated() {
        String now = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(new Date());
        syncPreferences.edit().putString("opportunities_last_updated", now).apply();
    }

    private ScholarshipEntity toEntity(ScholarshipItem item) {
        ScholarshipEntity entity = new ScholarshipEntity();
        entity.id = item.getId();
        entity.title = item.getTitle();
        entity.institution = item.getInstitution();
        entity.degreeLevel = item.getDegreeLevel();
        entity.deadline = item.getDeadline();
        entity.applyUrl = item.getApplyUrl();
        entity.description = item.getDescription();
        entity.location = item.getLocation();
        entity.mastercardFoundation = item.isMastercardFoundation();
        entity.category = item.getCategory();
        entity.eligibility = item.getEligibility();
        entity.field = item.getField();
        entity.funding = item.getFunding();
        entity.opportunityType = item.getOpportunityType();
        entity.tags = item.getTags();
        entity.addedAt = item.getAddedAt();
        entity.bookmarked = item.isBookmarked();
        entity.featured = item.isFeatured();
        entity.published = item.isPublished();
        entity.archived = item.isArchived();
        entity.closedOverride = item.isClosedOverride();
        return entity;
    }

    private ScholarshipItem fromEntity(ScholarshipEntity entity) {
        return new ScholarshipItem(
                entity.id, entity.title, entity.institution, entity.degreeLevel,
                entity.deadline, entity.applyUrl, entity.description, entity.location,
                entity.mastercardFoundation, entity.category,
                entity.eligibility, entity.field, entity.funding, entity.opportunityType,
                entity.tags, entity.addedAt, entity.bookmarked, entity.featured,
                entity.published, entity.archived, entity.closedOverride);
    }

    public List<PillarItem> getPillars() {
        List<PillarItem> pillars = new ArrayList<>();
        pillars.add(new PillarItem(
                "speaking",
                "Public Speaking",
                "Master the art of communication and find your voice to influence change.",
                R.drawable.ic_public_speaking,
                R.color.pillar_speaking,
                R.color.pillar_speaking_bg,
                "Our public speaking program trains you in stage confidence, speech formulation, articulation, and persuasive delivery. Through practical workshops and constructive critiques, we turn aspiring speakers into confident leaders."
        ));
        pillars.add(new PillarItem(
                "leadership",
                "Leadership Excellence",
                "Develop the skills to lead with integrity, vision, and purpose.",
                R.drawable.ic_leadership,
                R.color.pillar_leadership,
                R.color.pillar_leadership_bg,
                "We cultivate visionary, ethical leadership. Learn strategic decision making, empathy, team building, conflict resolution, and purpose-driven mentorship to build legacy-defining impact in organizations and communities."
        ));
        pillars.add(new PillarItem(
                "mental_health",
                "Mental Health",
                "Promoting mental well-being and emotional intelligence as a core component of success.",
                R.drawable.ic_mental_health,
                R.color.pillar_mental,
                R.color.pillar_mental_bg,
                "True leadership begins from within. We create safe spaces for mental wellness, emotional intelligence, stress management, and peer support to nurture balanced and resilient leaders."
        ));
        pillars.add(new PillarItem(
                "academics",
                "Academics",
                "Encouraging academic excellence and intellectual growth through rigorous study.",
                R.drawable.ic_academics,
                R.color.pillar_academic,
                R.color.pillar_academic_bg,
                "Striving for intellectual rigor. Access structured study sessions, academic mentorship, collaborative learning networks, and centralized course material repositories to achieve academic distinction."
        ));
        return pillars;
    }

    public List<CatalogueItem> getCatalogue() {
        List<CatalogueItem> items = new ArrayList<>();
        // Public Speaking
        items.add(new CatalogueItem("c1", "Empowering Voices", "Public Speaking", "Empowering voices to inspire change across platforms.", R.drawable.ic_public_speaking));
        items.add(new CatalogueItem("c2", "Mastering the Stage", "Public Speaking", "Techniques for stage command and captivating presence.", R.drawable.ic_public_speaking));
        items.add(new CatalogueItem("c3", "Confidence in Communication", "Public Speaking", "Overcoming anxiety and speaking with conviction.", R.drawable.ic_public_speaking));
        items.add(new CatalogueItem("c4", "Captivating the Audience", "Public Speaking", "Storytelling frameworks and interactive audience engagement.", R.drawable.ic_public_speaking));
        items.add(new CatalogueItem("c5", "Practical Workshops", "Public Speaking", "Hands-on oratorical sessions and peer reviews.", R.drawable.ic_public_speaking));

        // Leadership
        items.add(new CatalogueItem("c6", "Next-Gen Leadership", "Leadership", "Guiding the next generation of ethical and visionary leaders.", R.drawable.ic_leadership));
        items.add(new CatalogueItem("c7", "Building Visionary Leaders", "Leadership", "Strategic alignment and purposeful community action.", R.drawable.ic_leadership));
        items.add(new CatalogueItem("c8", "Interactive Leadership Sessions", "Leadership", "Simulation exercises in governance and leadership ethics.", R.drawable.ic_leadership));
        items.add(new CatalogueItem("c9", "Team Building & Strategy", "Leadership", "Collaborative team dynamics and goal achievement.", R.drawable.ic_leadership));
        items.add(new CatalogueItem("c10", "Visionary Thinking", "Leadership", "Cultivating long-term mindset and innovation for societal impact.", R.drawable.ic_leadership));

        // Mental Wellness
        items.add(new CatalogueItem("c11", "Safe Spaces for Growth", "Mental Health", "Creating secure environments for vulnerability and healing.", R.drawable.ic_mental_health));
        items.add(new CatalogueItem("c12", "Holistic Well-being", "Mental Health", "Balancing mind, body, and emotions for high performance.", R.drawable.ic_mental_health));
        items.add(new CatalogueItem("c13", "Supportive Community", "Mental Health", "Peer-led wellness circles and mutual encouragement.", R.drawable.ic_mental_health));
        items.add(new CatalogueItem("c14", "Group Support Sessions", "Mental Health", "Structured emotional intelligence and wellness discussions.", R.drawable.ic_mental_health));

        // Academics
        items.add(new CatalogueItem("c15", "Academic Focus", "Academics", "Striving for excellence in university and college education.", R.drawable.ic_academics));
        items.add(new CatalogueItem("c16", "Dedicated Study Sessions", "Academics", "Focused cohort study pods and research methodologies.", R.drawable.ic_academics));
        items.add(new CatalogueItem("c17", "Mentorship & Guidance", "Academics", "Senior student and lecturer guidance for academic success.", R.drawable.ic_academics));
        items.add(new CatalogueItem("c18", "Collaborative Learning", "Academics", "Peer revision circles and knowledge exchange.", R.drawable.ic_academics));

        return items;
    }

    public List<LeadershipMember> getLeadershipTeam() {
        List<LeadershipMember> leaders = new ArrayList<>();
        leaders.add(new LeadershipMember(
                "Founder & Chairman",
                "Dennis Kimathi",
                "At DEKIMU, we believe in training leadership in all its ramifications; corporate and institutional. We are defined by excellence and exceptionalism. We want to redefine leadership across Africa and Kenya. Join us in this generational moment. Change and be the change we want in our world.",
                "info@dekimu.org"
        ));
        leaders.add(new LeadershipMember(
                "Vice Chairperson",
                "Hibaq Noor",
                "Proudly welcoming you to a transformative experience designed to shape strong minds, sharp voices, and bold leaders.",
                "info@dekimu.org"
        ));
        leaders.add(new LeadershipMember(
                "Organising Secretary's Desk",
                "Executive Desk",
                "At DEKIMU, we are committed to developing purpose-driven leaders through holistic training. We believe in raising a new breed of leaders — bold, balanced, and purpose-driven.",
                "0706 822 796 / 0759 329 945"
        ));
        leaders.add(new LeadershipMember(
                "Media In-Charge",
                "Communications Team",
                "As the Media in-charge of the DEKIMU SPACE program, we shape and amplify the voice of our initiative across digital and traditional platforms, ensuring our message resonates with diverse audiences.",
                "info@dekimu.org"
        ));
        // Supplied profile image only. Association wording and all other text
        // have been removed at the user's request.
        leaders.add(new LeadershipMember(
                "",
                "",
                "",
                "",
                R.drawable.ahlam_mohammad_profile
        ));
        return leaders;
    }

    private List<ScholarshipItem> buildSeedScholarships() {
        List<ScholarshipItem> list = new ArrayList<>();

        list.add(new ScholarshipItem(
                "sch_1",
                "Mastercard Foundation Scholars Program",
                "University of Rwanda",
                "Undergraduate",
                "12 Oct 2026",
                "https://lnkd.in/eJh6B_jX",
                "Full funding program providing tuition, accommodation, stipend, and leadership development for African undergraduate scholars.",
                "Rwanda",
                true,
                "Africa"
        ));

        list.add(new ScholarshipItem(
                "sch_2",
                "Mastercard Foundation Scholars Program",
                "African Leadership University (ALU)",
                "Undergraduate",
                "30 Nov 2026",
                "https://lnkd.in/eAjkVN9k",
                "Transformative undergraduate scholarship program targeting emerging ethical leaders from across the African continent.",
                "Rwanda",
                true,
                "Africa"
        ));

        list.add(new ScholarshipItem(
                "sch_3",
                "Mastercard Foundation Scholars Program",
                "African Leadership College of Higher Education",
                "Undergraduate",
                "14 Nov 2026",
                "https://lnkd.in/eSteVyzF",
                "Comprehensive higher education scholarship nurturing entrepreneurial drive and problem-solving skills.",
                "Mauritius",
                true,
                "Africa"
        ));

        list.add(new ScholarshipItem(
                "sch_4",
                "Mastercard Foundation Scholars Program",
                "Ashesi University",
                "Undergraduate",
                "December 2026",
                "https://lnkd.in/eVsSpN_a",
                "Full tuition and living support for bright young Africans demonstrating academic prowess and passion for community service.",
                "Ghana",
                true,
                "Africa"
        ));

        list.add(new ScholarshipItem(
                "sch_5",
                "Mastercard Foundation Scholars Program",
                "University of Edinburgh",
                "Graduate",
                "Pre-app: 19 Oct 2026",
                "https://lnkd.in/eEQ8MtCd",
                "Postgraduate degree scholarships for promising African students committed to driving change upon returning home.",
                "United Kingdom",
                true,
                "Global"
        ));

        list.add(new ScholarshipItem(
                "sch_6",
                "Mastercard Foundation Scholars Program",
                "EARTH University",
                "Undergraduate",
                "31 Jan 2027",
                "https://lnkd.in/dAHZTmVN",
                "Undergraduate leadership and agricultural science scholarship for young visionaries from rural African communities.",
                "Costa Rica / Global",
                true,
                "Global"
        ));

        list.add(new ScholarshipItem(
                "sch_7",
                "Mastercard Foundation Scholars Program",
                "Carnegie Mellon University Africa",
                "Graduate",
                "15 Dec 2026",
                "https://lnkd.in/dGFaJtV9",
                "Master's level technology and engineering scholarship preparing future leaders for Africa's digital economy.",
                "Rwanda",
                true,
                "Africa"
        ));

        list.add(new ScholarshipItem(
                "sch_8",
                "Mastercard Foundation Scholars Program",
                "University of Cape Town (UCT)",
                "Graduate",
                "31 Oct 2026",
                "https://lnkd.in/ecmTZZe4",
                "Postgraduate scholarship providing holistic support, academic mentoring, and financial coverage.",
                "South Africa",
                true,
                "Africa"
        ));

        list.add(new ScholarshipItem(
                "sch_9",
                "Mastercard Foundation Scholars Program",
                "University of Cambridge",
                "Graduate",
                "Dec / Jan (Course Dependent)",
                "https://lnkd.in/ex7-WeDK",
                "Prestigious Master's scholarship for high-achieving African graduates aiming to impact their home countries.",
                "United Kingdom",
                true,
                "Global"
        ));

        list.add(new ScholarshipItem(
                "sch_10",
                "Mastercard Foundation Scholars Program",
                "Sciences Po",
                "Graduate",
                "Mid December 2026",
                "https://lnkd.in/dthr2HCi",
                "Specialized graduate scholarship in social sciences, public policy, and international relations for African students.",
                "France",
                true,
                "Global"
        ));

        list.add(new ScholarshipItem(
                "sch_11",
                "Mastercard Foundation Scholars Program",
                "UC Berkeley",
                "Graduate",
                "Dec / Jan (Program Dependent)",
                "https://lnkd.in/dDXsaGhg",
                "Graduate scholarship support for African students across engineering, business, development practice, and public health.",
                "United States",
                true,
                "Global"
        ));

        list.add(new ScholarshipItem(
                "sch_12",
                "Jim Leech Mastercard Foundation Fellowship",
                "Queen's University",
                "Fellowship",
                "1 Dec 2026",
                "https://lnkd.in/dPwu5QXr",
                "An 8-month entrepreneurship fellowship program offering financial stipends, seed pitch opportunities, and business mentorship.",
                "Canada / Remote",
                true,
                "Global",
                "", "", "", "Fellowship", "", "", false, false, true, false
        ));

        list.add(new ScholarshipItem(
                "sch_13",
                "International Students Program",
                "Queen's University",
                "Undergraduate / Graduate",
                "Rolling / Open",
                "https://www.queensu.ca/admission/international/students?gad_source=1&gad_campaignid=24349712376&gclid=CjwKCAiAq5rYBhB-EiwAhj1RdtyvpE2ZQCzT0IebQsSbm1IzKJXOkoWrqpC0ThBX0PXGwyKdXeXwdBoCcZMQAvD_BwE",
                "Comprehensive portal for international student entry, financial aid, and merit awards at Queen's University.",
                "Canada",
                false,
                "Global"
        ));

        return list;
    }

    /** Local-first read: the UI never waits for a network connection. */
    public List<ScholarshipItem> getScholarships() {
        List<ScholarshipItem> items = new ArrayList<>();
        for (ScholarshipEntity entity : scholarshipDao.getAll()) {
            // Public browse shows only published, non-archived records.
            if (entity.published && !entity.archived) {
                items.add(fromEntity(entity));
            }
        }
        return items;
    }

    /**
     * Merges a remote snapshot into Room without destroying local user state.
     * Bookmarks, local archive decisions and closed overrides stay with the
     * device; remote content is only applied when the response is valid.
     */
    public synchronized void applyRemoteScholarships(List<ScholarshipItem> remoteItems) {
        if (remoteItems == null || remoteItems.isEmpty()) {
            return;
        }

        List<ScholarshipEntity> merged = new ArrayList<>();
        String now = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(new Date());
        for (ScholarshipItem item : remoteItems) {
            if (item == null || item.getId() == null || item.getId().trim().isEmpty()
                    || item.getTitle() == null || item.getTitle().trim().isEmpty()) {
                continue;
            }

            ScholarshipEntity existing = scholarshipDao.getById(item.getId());
            if (existing != null) {
                item.setBookmarked(existing.bookmarked);
                item.setArchived(existing.archived);
                item.setClosedOverride(existing.closedOverride);
            }
            if (item.getAddedAt() == null || item.getAddedAt().trim().isEmpty()) {
                item.setAddedAt(now);
            }
            merged.add(toEntity(item));
        }

        if (!merged.isEmpty()) {
            scholarshipDao.insertAll(merged);
            touchLastUpdated();
        }
    }

    public synchronized void addScholarship(ScholarshipItem item) {
        if (item == null) {
            return;
        }
        if (item.getAddedAt() == null || item.getAddedAt().isEmpty()) {
            item.setAddedAt(new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(new Date()));
        }
        item.setPublished(true);
        scholarshipDao.insert(toEntity(item));
        touchLastUpdated();
    }

    /** Admin-ready local data operations. A remote source can later replace this DAO. */
    public List<ScholarshipItem> getAdminScholarships() {
        List<ScholarshipItem> items = new ArrayList<>();
        for (ScholarshipEntity entity : scholarshipDao.getAllForAdmin()) {
            items.add(fromEntity(entity));
        }
        return items;
    }

    public synchronized void saveDraft(ScholarshipItem item) {
        if (item == null) {
            return;
        }
        if (item.getId() == null || item.getId().isEmpty()) {
            item.setId(java.util.UUID.randomUUID().toString());
        }
        if (item.getAddedAt() == null || item.getAddedAt().isEmpty()) {
            item.setAddedAt(new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(new Date()));
        }
        item.setPublished(false);
        scholarshipDao.insert(toEntity(item));
        touchLastUpdated();
    }

    public synchronized void updateScholarship(ScholarshipItem item) {
        if (item != null && scholarshipDao.getById(item.getId()) != null) {
            scholarshipDao.update(toEntity(item));
            touchLastUpdated();
        }
    }

    public synchronized void deleteScholarship(String id) {
        if (id == null) {
            return;
        }
        ScholarshipEntity entity = scholarshipDao.getById(id);
        if (entity != null) {
            scholarshipDao.delete(entity);
            touchLastUpdated();
        }
    }

    public synchronized void setFeatured(String id, boolean featured) {
        scholarshipDao.setFeatured(id, featured);
        touchLastUpdated();
    }

    public synchronized void setArchived(String id, boolean archived) {
        scholarshipDao.setArchived(id, archived);
        touchLastUpdated();
    }

    public synchronized void publishScholarship(String id) {
        scholarshipDao.setPublished(id, true);
        touchLastUpdated();
    }

    public synchronized void markScholarshipClosed(String id) {
        scholarshipDao.setClosedOverride(id, true);
        touchLastUpdated();
    }

    public synchronized boolean toggleBookmark(String id) {
        if (id == null) {
            return false;
        }
        ScholarshipEntity entity = scholarshipDao.getById(id);
        if (entity == null) {
            return false;
        }
        boolean next = !entity.bookmarked;
        scholarshipDao.setBookmarked(id, next);
        return next;
    }

    public ScholarshipItem getScholarshipById(String id) {
        if (id == null) {
            return null;
        }
        ScholarshipEntity entity = scholarshipDao.getById(id);
        return entity == null ? null : fromEntity(entity);
    }

    public List<ScholarshipItem> getBookmarkedScholarships() {
        List<ScholarshipItem> saved = new ArrayList<>();
        for (ScholarshipEntity entity : scholarshipDao.getBookmarked()) {
            saved.add(fromEntity(entity));
        }
        return saved;
    }

    public List<ScholarshipItem> getRecentlyAddedScholarships() {
        List<ScholarshipItem> recent = new ArrayList<>();
        for (ScholarshipItem item : getScholarships()) {
            if (item.getAddedAt() != null && !item.getAddedAt().isEmpty()) {
                recent.add(item);
            }
        }
        return recent;
    }

    /** Founder documentary sections. Only supplied DEKIMU language is used. */
    public List<FounderSection> getFounderSections() {
        List<FounderSection> sections = new ArrayList<>();
        sections.add(new FounderSection(
                "my_story",
                "MY STORY",
                "This space is reserved for the founder's own account. The full narrative, "
                        + "milestones and reflections will be published here as DEKIMU supplies them. "
                        + "No dates, awards or achievements are added without a confirmed source."));
        sections.add(new FounderSection(
                "journey",
                "THE JOURNEY",
                "DEKIMU's documented journey is carried by four pillars: public speaking, "
                        + "leadership excellence, mental wellness and academic excellence. "
                        + "These pillars shape every learning session, chapter and opportunity in the ecosystem."));
        sections.add(new FounderSection(
                "why_dekimu",
                "WHY DEKIMU",
                appContext.getString(R.string.org_tagline)));
        sections.add(new FounderSection(
                "vision",
                "VISION",
                appContext.getString(R.string.vision_description)));
        sections.add(new FounderSection(
                "today",
                "DEKIMU TODAY",
                "DEKIMU now brings learning, opportunities, chapters, stories and "
                        + "community together in one offline-first app for Kenya, Africa and beyond."));
        return sections;
    }

    /** Chapters are data-driven; adding another chapter does not change the UI code. */
    public List<Chapter> getChapters() {
        List<Chapter> chapters = new ArrayList<>();
        chapters.add(new Chapter(
                "chapter_dekimu",
                "DEKIMU Chapter",
                "Institution to be confirmed",
                "Location to be confirmed",
                "A local DEKIMU community unit. Chapter-specific information is supplied by DEKIMU as each chapter is established.",
                "Chapter leadership is announced by DEKIMU.",
                "Activities are defined by each chapter and published here when confirmed.",
                "Chapter announcements appear here when published.",
                "Revision pods, notes and session materials are made available by the chapter.",
                "Scholarships and opportunities relevant to the chapter are available in the Opportunities portal.",
                "Photographs from chapter activities are added to the DEKIMU gallery.",
                "Members and community contacts are shown here once supplied.",
                "info@dekimu.org",
                R.drawable.chapter_community_external
        ));
        return chapters;
    }

    /** Expandable taxonomy used by the Opportunities portal. */
    public List<OpportunityCategory> getOpportunityCategories() {
        List<OpportunityCategory> categories = new ArrayList<>();
        categories.add(new OpportunityCategory("scholarships", "Scholarships",
                "Funded study opportunities across Africa and the world."));
        categories.add(new OpportunityCategory("fellowships", "Fellowships",
                "Leadership, entrepreneurship and research fellowships."));
        categories.add(new OpportunityCategory("university", "University Opportunities",
                "Undergraduate and graduate entry, aid and merit awards."));
        categories.add(new OpportunityCategory("leadership", "Leadership Opportunities",
                "Programmes that identify and train emerging leaders."));
        categories.add(new OpportunityCategory("academic", "Academic Opportunities",
                "Research, revision and scholarly development pathways."));
        categories.add(new OpportunityCategory("entrepreneurship", "Entrepreneurship Opportunities",
                "Incubation, seed funding and enterprise mentorship."));
        categories.add(new OpportunityCategory("other", "Other Opportunities",
                "Additional programmes added by DEKIMU administrators."));
        return categories;
    }

    public List<ChapterEventItem> getChapterEvents() {
        List<ChapterEventItem> events = new ArrayList<>();

        events.add(new ChapterEventItem(
                "ev_1",
                "DEKIMU Organization Anatomy Revision Session",
                "Weekly - Every Wednesday 5:00 PM",
                "Institutional Chapter Main Hall / Online Pod",
                "Interactive deep-dive session analyzing organization structure, leadership dynamics, and academic peer revision.",
                "Anatomy Revision Session",
                "info@dekimu.org"
        ));

        events.add(new ChapterEventItem(
                "ev_2",
                "Public Speaking Masterclass & Oratorical Lab",
                "Bi-Weekly - Saturdays 10:00 AM",
                "Campus Leadership Center",
                "Practical stage performance, speech drafting, articulation practice, and constructive peer evaluation.",
                "Leadership Lab",
                "info@dekimu.org"
        ));

        events.add(new ChapterEventItem(
                "ev_3",
                "Mental Wellness & Peer Support Circle",
                "Monthly First Friday 4:00 PM",
                "Student Wellness Sanctuary",
                "Safe, supportive environment focused on emotional intelligence, stress reduction, and academic balance.",
                "Wellness Circle",
                "info@dekimu.org"
        ));

        return events;
    }

    public List<FaqItem> getFaqs() {
        List<FaqItem> faqs = new ArrayList<>();
        faqs.add(new FaqItem(
                "How do I join DEKIMU?",
                "Open the Enrollment screen and send your details to DEKIMU from your email app. The team will confirm the next steps directly."
        ));
        faqs.add(new FaqItem(
                "What are the benefits of joining?",
                "You'll gain access to expert public speaking training, leadership mentorship, mental health workshops, academic resources, scholarship portals, and a supportive community of like-minded individuals."
        ));
        faqs.add(new FaqItem(
                "Can I access the scholarship directory offline?",
                "Yes! All 13+ university scholarships and local chapter opportunities are saved offline directly on your device."
        ));
        return faqs;
    }

    private final List<GalleryItem> customGalleryItems = new ArrayList<>();

    public List<GalleryItem> getGalleryMoments() {
        List<GalleryItem> moments = new ArrayList<>();
        moments.add(new GalleryItem("DEKIMU Gallery — Leadership", "", "", R.drawable.dekimu_gallery_01));
        moments.add(new GalleryItem("DEKIMU Gallery — Community", "", "", R.drawable.dekimu_gallery_02));
        moments.add(new GalleryItem("DEKIMU Gallery — Session", "", "", R.drawable.dekimu_gallery_03));
        moments.add(new GalleryItem("DEKIMU Gallery — Momentum", "", "", R.drawable.dekimu_gallery_04));
        moments.add(new GalleryItem("DEKIMU Learning Session", "", "", R.drawable.dekimu_learning_session_01));
        moments.add(new GalleryItem("DEKIMU Chapter Community", "", "", R.drawable.dekimu_chapter_community_01));
        // Bundled engagement photographs; images are local, no Google Photos source links.
        moments.add(new GalleryItem("Engagement with Her Excellency, the Ambassador of Cuba.",
                "", "", R.drawable.dekimu_session_01, "",
                "Diplomatic and international engagement.",
                "DEKIMU engagement with Her Excellency, the Ambassador of Cuba.",
                "Diplomatic and international relations"));
        moments.add(new GalleryItem("Meeting with Vice Chancellor Prof. Chris of East Africa University.",
                "", "", R.drawable.dekimu_session_02, "",
                "University and institutional engagement.",
                "DEKIMU meeting with Vice Chancellor Prof. Chris of East Africa University.",
                "University and institutional engagements"));
        moments.add(new GalleryItem("Engagement with Senior Counsel Dr. Muthomi Thiankolu.",
                "", "", R.drawable.dekimu_session_03, "",
                "Leadership, legal and professional engagement.",
                "DEKIMU engagement with Senior Counsel Dr. Muthomi Thiankolu.",
                "Legal, leadership and professional engagements"));
        moments.add(new GalleryItem("Engagement with Prof. P. L. O. Lumumba.",
                "", "", R.drawable.dekimu_session_04, "",
                "Leadership and distinguished engagement.",
                "DEKIMU engagement with Prof. P. L. O. Lumumba.",
                "Leadership and distinguished engagements"));
        moments.add(new GalleryItem("Institutional engagement",
                "", "", R.drawable.dekimu_session_05, "",
                "Office engagement photograph. Identities and event details are not confirmed.",
                "Two people in an office setting; identities and event details are not confirmed.",
                "Institutional and public-sector engagements"));
        moments.add(new GalleryItem("Group photograph with the Ugandan flag",
                "", "", R.drawable.dekimu_uganda_session, "",
                "Group photograph with the Ugandan flag. Event details are not confirmed.",
                "Group of people holding the Ugandan flag; event details are not confirmed.",
                "Diplomatic and international relations"));
        moments.add(new GalleryItem("Visitors\u2019 book",
                "", "", R.drawable.dekimu_visitors_book, "",
                "Person signing a visitors\u2019 book at a table with small national flags. Identity and event are not confirmed.",
                "Person signing a visitors\u2019 book at a table with small national flags; identity and event are not confirmed.",
                "Official visits and milestones"));
        moments.add(new GalleryItem("Public speaking engagement",
                "", "", R.drawable.dekimu_public_speaking, "",
                "Speaker at a lectern with national flags. Identity and event details are not confirmed.",
                "Speaker at a lectern with national flags; identity and event details are not confirmed.",
                "Conferences, forums and public speaking"));
        moments.add(new GalleryItem("School outreach photograph",
                "", "", R.drawable.dekimu_school_outreach, "",
                "Students and an adult outside a school building. School name and event details are not confirmed.",
                "Students and an adult outside a school building; school name and event details are not confirmed.",
                "Education outreach and school visits"));
        moments.addAll(customGalleryItems);
        return moments;
    }

    public synchronized void addGalleryItem(GalleryItem item) {
        if (item != null) {
            customGalleryItems.add(item);
        }
    }
}
