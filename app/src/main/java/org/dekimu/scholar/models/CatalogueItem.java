package org.dekimu.scholar.models;

public class CatalogueItem {
    private final String id;
    private final String title;
    private final String category;
    private final String description;
    private final int iconResId;

    public CatalogueItem(String id, String title, String category, String description, int iconResId) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.iconResId = iconResId;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getIconResId() { return iconResId; }
}
