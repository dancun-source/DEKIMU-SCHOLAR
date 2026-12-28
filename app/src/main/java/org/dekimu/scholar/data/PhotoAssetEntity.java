package org.dekimu.scholar.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * A photograph in the local Managing Director library.
 *
 * The original upload is preserved on disk. A display derivative is used by
 * the app so large camera files are never decoded at full resolution in list
 * views. The status field is the approval workflow state.
 */
@Entity(tableName = "photo_assets", indices = {@Index("status"), @Index("sortOrder")})
public class PhotoAssetEntity {

    @PrimaryKey
    @NonNull
    public String id = "";

    public String title = "";
    public String caption = "";
    public String altText = "";
    public String category = "";
    public String placement = "";

    /** DRAFT, PENDING_REVIEW, APPROVED, PUBLISHED, REJECTED or ARCHIVED. */
    public String status = "DRAFT";

    /** Bundled project photograph (true) or user-uploaded file (false). */
    public boolean bundled;

    /** Drawable resource name for bundled images, e.g. dekimu_session_01. */
    public String resName = "";

    /** Original file retained in app-private storage. */
    public String originalPath = "";

    /** Display derivative used by the app. */
    public String displayPath = "";

    /** Explicit confirmation flags; they are never inferred. */
    public boolean consentConfirmed;
    public boolean identityConfirmed;

    public int sortOrder;
    public long createdAt;
    public long updatedAt;
    public String lastActor = "";
}
