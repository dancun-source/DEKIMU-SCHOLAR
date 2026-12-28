package org.dekimu.scholar.models;

public class PillarItem {
    private final String id;
    private final String title;
    private final String description;
    private final int iconResId;
    private final int accentColorResId;
    private final int bgResId;
    private final String details;

    public PillarItem(String id, String title, String description, int iconResId, int accentColorResId, int bgResId, String details) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconResId = iconResId;
        this.accentColorResId = accentColorResId;
        this.bgResId = bgResId;
        this.details = details;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getIconResId() { return iconResId; }
    public int getAccentColorResId() { return accentColorResId; }
    public int getBgResId() { return bgResId; }
    public String getDetails() { return details; }
}
