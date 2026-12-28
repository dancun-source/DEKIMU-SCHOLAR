package org.dekimu.scholar.models;

/** Generic chapter unit. DEKIMU is the parent; chapters are replaceable branches. */
public class Chapter {
    private final String id;
    private final String name;
    private final String institution;
    private final String location;
    private final String description;
    private final String leadership;
    private final String activities;
    private final String announcements;
    private final String learning;
    private final String opportunities;
    private final String gallery;
    private final String members;
    private final String contact;
    private final int imageResId;

    public Chapter(String id, String name, String institution, String location, String description,
                   String leadership, String activities, String announcements, String learning,
                   String opportunities, String gallery, String members, String contact, int imageResId) {
        this.id = id;
        this.name = name;
        this.institution = institution;
        this.location = location;
        this.description = description;
        this.leadership = leadership;
        this.activities = activities;
        this.announcements = announcements;
        this.learning = learning;
        this.opportunities = opportunities;
        this.gallery = gallery;
        this.members = members;
        this.contact = contact;
        this.imageResId = imageResId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getInstitution() { return institution; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getLeadership() { return leadership; }
    public String getActivities() { return activities; }
    public String getAnnouncements() { return announcements; }
    public String getLearning() { return learning; }
    public String getOpportunities() { return opportunities; }
    public String getGallery() { return gallery; }
    public String getMembers() { return members; }
    public String getContact() { return contact; }
    public int getImageResId() { return imageResId; }
}
