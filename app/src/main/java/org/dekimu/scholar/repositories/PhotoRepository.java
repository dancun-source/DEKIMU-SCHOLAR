package org.dekimu.scholar.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import org.dekimu.scholar.data.DekimuDatabase;
import org.dekimu.scholar.data.PhotoAssetEntity;
import org.dekimu.scholar.data.PhotoAuditEntity;
import org.dekimu.scholar.data.PhotoDao;
import org.dekimu.scholar.media.PhotoStorage;
import org.dekimu.scholar.models.GalleryItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Local, offline-first source of truth for the photograph library and its
 * approval workflow. This is intentionally a local framework: device
 * credentials protect access, but production role-based authorization and
 * server-side audit retention still require a backend.
 */
public class PhotoRepository {

    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_PENDING = "PENDING_REVIEW";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_PUBLISHED = "PUBLISHED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_ARCHIVED = "ARCHIVED";

    public static final String ACTOR_LOCAL = "Local device operator";

    /**
     * Increment whenever bundled seed captions or supplied photographs change.
     * Existing published records are recaptioned in place; rows added by staff
     * or replaced by staff are never overwritten.
     */
    private static final int SEED_VERSION = 3;

    public static final String[] CATEGORIES = {
            "Leadership & student representation",
            "Diplomatic and international relations",
            "University and institutional engagements",
            "Legal, leadership and professional engagements",
            "Leadership and distinguished engagements",
            "Institutional and public-sector engagements",
            "Education outreach and school visits",
            "Conferences, forums and public speaking",
            "Official visits and milestones"
    };

    public static final String[] PLACEMENTS = {
            "Gallery",
            "Institutional engagements",
            "Distinguished engagements",
            "Leadership profiles",
            "Education outreach",
            "Conferences and public speaking",
            "Official visits"
    };

    private static PhotoRepository instance;

    private final Context appContext;
    private final PhotoDao photoDao;
    private final SharedPreferences preferences;

    public static synchronized PhotoRepository getInstance(Context context) {
        if (instance == null) {
            instance = new PhotoRepository(context.getApplicationContext());
        }
        return instance;
    }

    private PhotoRepository(Context context) {
        appContext = context;
        photoDao = DekimuDatabase.getInstance(context).photoDao();
        preferences = context.getSharedPreferences("dekimu_photo_library", Context.MODE_PRIVATE);
        seedExistingProjectPhotographs();
    }

    private void seedExistingProjectPhotographs() {
        int previousSeedVersion = preferences.getInt("seed_version", 0);
        if (previousSeedVersion >= SEED_VERSION) {
            return;
        }

        List<PhotoAssetEntity> seed = buildSeedPhotos();
        if (photoDao.count() == 0) {
            photoDao.insertAll(seed);
            insertLibraryAudit("LIBRARY_INITIALISED",
                    "Bundled project photographs imported as published. Consent and identity confirmations remain unverified.");
        } else {
            int added = 0;
            int updated = 0;
            for (PhotoAssetEntity candidate : seed) {
                PhotoAssetEntity existing = photoDao.getById(candidate.id);
                if (existing == null) {
                    photoDao.insert(candidate);
                    added++;
                } else if (existing.bundled) {
                    boolean changed = false;
                    if (previousSeedVersion < 2) {
                        // Initial brief migration for older installations.
                        existing.title = candidate.title;
                        existing.caption = candidate.caption;
                        existing.altText = candidate.altText;
                        existing.category = candidate.category;
                        existing.placement = candidate.placement;
                        existing.resName = candidate.resName;
                        changed = true;
                    } else {
                        // Only replace known boilerplate captions; preserve staff edits.
                        String migratedCaption = migrateLegacyCaption(existing.caption);
                        if (migratedCaption != null) {
                            existing.caption = migratedCaption;
                            changed = true;
                        }
                    }
                    if (changed) {
                        existing.updatedAt = System.currentTimeMillis();
                        existing.lastActor = ACTOR_LOCAL;
                        photoDao.update(existing);
                        updated++;
                    }
                }
            }
            if (added > 0 || updated > 0) {
                insertLibraryAudit("BUNDLED_PHOTO_CONTENT_UPDATED",
                        updated + " bundled photographs updated and " + added
                                + " new photographs added. Status, order and reviewer confirmations preserved.");
            }
        }

        preferences.edit()
                .putInt("seed_version", SEED_VERSION)
                .remove("seeded")
                .apply();
    }

    private String migrateLegacyCaption(String caption) {
        if (caption == null) {
            return null;
        }
        switch (caption) {
            case "Diplomatic engagement supplied in the corrected photo placement brief.":
                return "Diplomatic and international engagement.";
            case "University engagement supplied in the corrected photo placement brief.":
                return "University and institutional engagement.";
            case "Professional engagement supplied in the corrected photo placement brief.":
                return "Leadership, legal and professional engagement.";
            case "Featured leadership and distinguished engagement supplied in the corrected photo placement brief.":
                return "Leadership and distinguished engagement.";
            default:
                return null;
        }
    }

    private List<PhotoAssetEntity> buildSeedPhotos() {
        List<PhotoAssetEntity> seed = new ArrayList<>();
        seed.add(seedPhoto("seed_gallery_01", "DEKIMU Gallery — Leadership", "",
                "DEKIMU Gallery — Leadership", "Leadership & student representation",
                "Gallery", "dekimu_gallery_01", 10));
        seed.add(seedPhoto("seed_gallery_02", "DEKIMU Gallery — Community", "",
                "DEKIMU Gallery — Community", "Education outreach and school visits",
                "Gallery", "dekimu_gallery_02", 20));
        seed.add(seedPhoto("seed_gallery_03", "DEKIMU Gallery — Session", "",
                "DEKIMU Gallery — Session", "Leadership & student representation",
                "Gallery", "dekimu_gallery_03", 30));
        seed.add(seedPhoto("seed_gallery_04", "DEKIMU Gallery — Momentum", "",
                "DEKIMU Gallery — Momentum", "Institutional and public-sector engagements",
                "Gallery", "dekimu_gallery_04", 40));
        seed.add(seedPhoto("seed_learning_01", "DEKIMU Learning Session", "",
                "DEKIMU Learning Session", "Education outreach and school visits",
                "Gallery", "dekimu_learning_session_01", 50));
        seed.add(seedPhoto("seed_chapter_01", "DEKIMU Chapter Community", "",
                "DEKIMU Chapter Community", "Leadership & student representation",
                "Gallery", "dekimu_chapter_community_01", 60));

        seed.add(seedPhoto("seed_session_01",
                "Engagement with Her Excellency, the Ambassador of Cuba.",
                "Diplomatic and international engagement.",
                "DEKIMU engagement with Her Excellency, the Ambassador of Cuba.",
                "Diplomatic and international relations", "Institutional engagements",
                "dekimu_session_01", 70));
        seed.add(seedPhoto("seed_session_02",
                "Meeting with Vice Chancellor Prof. Chris of East Africa University.",
                "University and institutional engagement.",
                "DEKIMU meeting with Vice Chancellor Prof. Chris of East Africa University.",
                "University and institutional engagements", "Institutional engagements",
                "dekimu_session_02", 80));
        seed.add(seedPhoto("seed_session_03",
                "Engagement with Senior Counsel Dr. Muthomi Thiankolu.",
                "Leadership, legal and professional engagement.",
                "DEKIMU engagement with Senior Counsel Dr. Muthomi Thiankolu.",
                "Legal, leadership and professional engagements", "Institutional engagements",
                "dekimu_session_03", 90));
        seed.add(seedPhoto("seed_session_04",
                "Engagement with Prof. P. L. O. Lumumba.",
                "Leadership and distinguished engagement.",
                "DEKIMU engagement with Prof. P. L. O. Lumumba.",
                "Leadership and distinguished engagements", "Institutional engagements",
                "dekimu_session_04", 100));
        seed.add(seedPhoto("seed_session_05",
                "Institutional engagement",
                "Office engagement photograph. Identities and event details are not confirmed.",
                "Two people in an office setting; identities and event details are not confirmed.",
                "Institutional and public-sector engagements", "Institutional engagements",
                "dekimu_session_05", 110));
        seed.add(seedPhoto("seed_uganda_01",
                "Group photograph with the Ugandan flag",
                "Group photograph with the Ugandan flag. Event details are not confirmed.",
                "Group of people holding the Ugandan flag; event details are not confirmed.",
                "Diplomatic and international relations", "Official visits",
                "dekimu_uganda_session", 120));
        seed.add(seedPhoto("seed_visitors_book_01",
                "Visitors\u2019 book",
                "Person signing a visitors\u2019 book at a table with small national flags. Identity and event are not confirmed.",
                "Person signing a visitors\u2019 book at a table with small national flags; identity and event are not confirmed.",
                "Official visits and milestones", "Official visits",
                "dekimu_visitors_book", 130));
        seed.add(seedPhoto("seed_public_speaking_01",
                "Public speaking engagement",
                "Speaker at a lectern with national flags. Identity and event details are not confirmed.",
                "Speaker at a lectern with national flags; identity and event details are not confirmed.",
                "Conferences, forums and public speaking", "Conferences and public speaking",
                "dekimu_public_speaking", 140));
        seed.add(seedPhoto("seed_school_outreach_01",
                "School outreach photograph",
                "Students and an adult outside a school building. School name and event details are not confirmed.",
                "Students and an adult outside a school building; school name and event details are not confirmed.",
                "Education outreach and school visits", "Education outreach",
                "dekimu_school_outreach", 150));
        return seed;
    }

    private void insertLibraryAudit(String action, String note) {
        PhotoAuditEntity audit = new PhotoAuditEntity();
        audit.photoId = "";
        audit.photoTitle = "Photo library";
        audit.action = action;
        audit.actor = ACTOR_LOCAL;
        audit.note = note;
        audit.timestamp = System.currentTimeMillis();
        photoDao.insertAudit(audit);
    }

    private PhotoAssetEntity seedPhoto(String id, String title, String caption, String altText,
                                       String category, String placement, String resName, int sortOrder) {
        PhotoAssetEntity item = new PhotoAssetEntity();
        item.id = id;
        item.title = title;
        item.caption = caption;
        item.altText = altText;
        item.category = category;
        item.placement = placement;
        item.status = STATUS_PUBLISHED;
        item.bundled = true;
        item.resName = resName;
        item.consentConfirmed = false;
        item.identityConfirmed = false;
        item.sortOrder = sortOrder;
        item.createdAt = System.currentTimeMillis();
        item.updatedAt = item.createdAt;
        item.lastActor = ACTOR_LOCAL;
        return item;
    }

    public List<PhotoAssetEntity> getAllPhotos() {
        return photoDao.getAll();
    }

    public List<PhotoAssetEntity> getPhotosByStatus(String status) {
        if (status == null || status.isEmpty()) {
            return photoDao.getAll();
        }
        return photoDao.getByStatus(status);
    }

    public PhotoAssetEntity getPhoto(String id) {
        return photoDao.getById(id);
    }

    public int countByStatus(String status) {
        return photoDao.countByStatus(status);
    }

    public int totalCount() {
        return photoDao.count();
    }

    public List<PhotoAuditEntity> getRecentAudits(int limit) {
        return photoDao.getRecentAudits(limit);
    }

    public List<PhotoAuditEntity> getAuditsForPhoto(String photoId) {
        return photoDao.getAuditsForPhoto(photoId);
    }

    public PhotoAssetEntity createImportedPhoto(PhotoStorage.ImportedPhoto imported, String actor) {
        PhotoAssetEntity item = new PhotoAssetEntity();
        item.id = UUID.randomUUID().toString();
        item.title = stripExtension(imported.displayName);
        item.caption = "";
        item.altText = "";
        item.category = "Institutional and public-sector engagements";
        item.placement = "Gallery";
        item.status = STATUS_DRAFT;
        item.bundled = false;
        item.originalPath = imported.originalPath;
        item.displayPath = imported.displayPath;
        item.sortOrder = photoDao.maxSortOrder() + 10;
        item.createdAt = System.currentTimeMillis();
        item.updatedAt = item.createdAt;
        item.lastActor = actor;
        photoDao.insert(item);
        audit(item, "UPLOAD", "Imported into private storage; display derivative generated.", actor);
        return item;
    }

    public void replaceImage(PhotoAssetEntity existing, PhotoStorage.ImportedPhoto imported, String actor) {
        if (existing == null) {
            return;
        }
        PhotoStorage.deleteAssetFiles(existing);
        existing.bundled = false;
        existing.resName = "";
        existing.originalPath = imported.originalPath;
        existing.displayPath = imported.displayPath;
        existing.status = STATUS_DRAFT;
        existing.updatedAt = System.currentTimeMillis();
        existing.lastActor = actor;
        photoDao.update(existing);
        audit(existing, "REPLACE_IMAGE", "Image replaced; approval restarted at draft.", actor);
    }

    public void updateMetadata(PhotoAssetEntity item, String title, String caption, String altText,
                               String category, String placement,
                               boolean consentConfirmed, boolean identityConfirmed, String actor) {
        if (item == null) {
            return;
        }
        item.title = title == null ? "" : title.trim();
        item.caption = caption == null ? "" : caption.trim();
        item.altText = altText == null ? "" : altText.trim();
        item.category = category == null ? "" : category;
        item.placement = placement == null ? "" : placement;
        item.consentConfirmed = consentConfirmed;
        item.identityConfirmed = identityConfirmed;
        item.updatedAt = System.currentTimeMillis();
        item.lastActor = actor;
        photoDao.update(item);
        audit(item, "EDIT", "Title, caption, alt text, category, placement or confirmations updated.", actor);
    }

    public boolean submitForReview(PhotoAssetEntity item, String actor) {
        if (item == null) {
            return false;
        }
        if (item.altText == null || item.altText.trim().isEmpty()) {
            return false;
        }
        if (item.title == null || item.title.trim().isEmpty()) {
            return false;
        }
        item.status = STATUS_PENDING;
        item.updatedAt = System.currentTimeMillis();
        item.lastActor = actor;
        photoDao.update(item);
        audit(item, "SUBMIT_REVIEW", "Submitted for Managing Director review.", actor);
        return true;
    }

    public void approve(PhotoAssetEntity item, String actor) {
        transition(item, STATUS_APPROVED, "APPROVE", "Approved for publishing.", actor);
    }

    public void reject(PhotoAssetEntity item, String actor, String note) {
        transition(item, STATUS_REJECTED, "REJECT",
                note == null || note.trim().isEmpty() ? "Rejected during review." : note.trim(), actor);
    }

    public void publish(PhotoAssetEntity item, String actor) {
        transition(item, STATUS_PUBLISHED, "PUBLISH", "Published to the public gallery.", actor);
    }

    public void archive(PhotoAssetEntity item, String actor) {
        transition(item, STATUS_ARCHIVED, "ARCHIVE", "Excluded from public display.", actor);
    }

    public void restore(PhotoAssetEntity item, String actor) {
        transition(item, STATUS_DRAFT, "RESTORE", "Restored to draft for review.", actor);
    }

    private void transition(PhotoAssetEntity item, String status, String action, String note, String actor) {
        if (item == null) {
            return;
        }
        item.status = status;
        item.updatedAt = System.currentTimeMillis();
        item.lastActor = actor;
        photoDao.update(item);
        audit(item, action, note, actor);
    }

    public void delete(PhotoAssetEntity item, String actor) {
        if (item == null) {
            return;
        }
        audit(item, "DELETE", "Removed from the local photo library.", actor);
        photoDao.deleteAuditsForPhoto(item.id);
        // Keep the deletion record after removing per-photo history.
        PhotoAuditEntity deletion = new PhotoAuditEntity();
        deletion.photoId = "";
        deletion.photoTitle = item.title;
        deletion.action = "DELETE";
        deletion.actor = actor;
        deletion.note = "Photograph and its file derivatives removed from the library.";
        deletion.timestamp = System.currentTimeMillis();
        photoDao.insertAudit(deletion);
        PhotoStorage.deleteAssetFiles(item);
        photoDao.delete(item);
    }

    public void move(PhotoAssetEntity item, int direction, String actor) {
        if (item == null || direction == 0) {
            return;
        }
        List<PhotoAssetEntity> all = photoDao.getAll();
        int index = -1;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id.equals(item.id)) {
                index = i;
                break;
            }
        }
        int target = index + (direction < 0 ? -1 : 1);
        if (index < 0 || target < 0 || target >= all.size()) {
            return;
        }
        PhotoAssetEntity other = all.get(target);
        int firstOrder = item.sortOrder;
        int secondOrder = other.sortOrder;
        photoDao.setSortOrder(item.id, secondOrder);
        photoDao.setSortOrder(other.id, firstOrder);
        item.sortOrder = secondOrder;
        other.sortOrder = firstOrder;
        audit(item, "REORDER", "Moved " + (direction < 0 ? "up" : "down") + " in the library.", actor);
    }

    public List<GalleryItem> getPublishedGalleryItems() {
        List<GalleryItem> items = new ArrayList<>();
        for (PhotoAssetEntity asset : photoDao.getPublished()) {
            int resId = asset.bundled ? PhotoStorage.resolveDrawable(appContext, asset.resName) : 0;
            String localPath = asset.bundled ? "" : asset.displayPath;
            if (resId == 0 && (localPath == null || localPath.isEmpty())) {
                continue;
            }
            items.add(new GalleryItem(
                    asset.title,
                    "",
                    "",
                    resId,
                    localPath,
                    asset.caption,
                    asset.altText,
                    asset.category
            ));
        }
        return items;
    }

    public String formatTimestamp(long timestamp) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(new Date(timestamp));
    }

    private void audit(PhotoAssetEntity item, String action, String note, String actor) {
        PhotoAuditEntity audit = new PhotoAuditEntity();
        audit.photoId = item.id;
        audit.photoTitle = item.title;
        audit.action = action;
        audit.actor = actor;
        audit.note = note;
        audit.timestamp = System.currentTimeMillis();
        photoDao.insertAudit(audit);
    }

    private String stripExtension(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Untitled photograph";
        }
        int dot = name.lastIndexOf('.');
        String candidate = dot > 0 ? name.substring(0, dot) : name;
        return candidate.trim().isEmpty() ? "Untitled photograph" : candidate.trim();
    }
}
