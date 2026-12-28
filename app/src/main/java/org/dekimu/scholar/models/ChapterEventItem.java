package org.dekimu.scholar.models;

public class ChapterEventItem {
    private final String id;
    private final String title;
    private final String eventDate;
    private final String location;
    private final String description;
    private final String category;
    private final String registrationUrl;

    public ChapterEventItem(String id, String title, String eventDate, String location,
                            String description, String category, String registrationUrl) {
        this.id = id;
        this.title = title;
        this.eventDate = eventDate;
        this.location = location;
        this.description = description;
        this.category = category;
        this.registrationUrl = registrationUrl;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getEventDate() {
        return eventDate;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getRegistrationUrl() {
        return registrationUrl;
    }
}
