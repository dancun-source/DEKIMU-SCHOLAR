package org.dekimu.scholar.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Local-first cache for opportunity data. */
@Entity(tableName = "scholarships")
public class ScholarshipEntity {
    @PrimaryKey
    @NonNull
    public String id;

    public String title;
    public String institution;
    public String degreeLevel;
    public String deadline;
    public String applyUrl;
    public String description;
    public String location;
    public boolean mastercardFoundation;
    public String category;
    public String eligibility;
    public String field;
    public String funding;
    public String opportunityType;
    public String tags;
    public String addedAt;
    public boolean bookmarked;
    public boolean featured;
    public boolean published;
    public boolean archived;

    @ColumnInfo(name = "closed_override", defaultValue = "0")
    public boolean closedOverride;
}
