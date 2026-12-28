package org.dekimu.scholar.models;

public class GalleryItem {
    private final String title;
    private final String imageUrl;
    private final String photoUrl;
    private final int imageResId;
    private final String localFilePath;
    private final String caption;
    private final String altText;
    private final String category;

    public GalleryItem(String title, String imageUrl, String photoUrl) {
        this(title, imageUrl, photoUrl, 0);
    }

    public GalleryItem(String title, String imageUrl, String photoUrl, int imageResId) {
        this(title, imageUrl, photoUrl, imageResId, "", "", "", "");
    }

    public GalleryItem(String title, String imageUrl, String photoUrl, int imageResId,
                       String localFilePath, String caption, String altText, String category) {
        this.title = title;
        this.imageUrl = imageUrl;
        this.photoUrl = photoUrl;
        this.imageResId = imageResId;
        this.localFilePath = localFilePath;
        this.caption = caption;
        this.altText = altText;
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getLocalFilePath() {
        return localFilePath;
    }

    public String getCaption() {
        return caption;
    }

    public String getAltText() {
        return altText;
    }

    public String getCategory() {
        return category;
    }
}
