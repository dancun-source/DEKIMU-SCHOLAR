package org.dekimu.scholar.data;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Append-only local audit record for photo-library actions. */
@Entity(tableName = "photo_audits", indices = {@Index("photoId"), @Index("timestamp")})
public class PhotoAuditEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String photoId = "";
    public String photoTitle = "";
    public String action = "";
    public String actor = "";
    public String note = "";
    public long timestamp;
}
