package org.dekimu.scholar.models;

/** A single opportunity. Unknown source fields stay empty instead of being invented. */
public class ScholarshipItem {
    private String id;
    private String title;
    private String institution;
    private String degreeLevel;
    private String deadline;
    private String applyUrl;
    private String description;
    private String location;
    private boolean mastercardFoundation;
    private String category; // "Africa", "Kenya", "Global"

    private String eligibility;
    private String field;
    private String funding;
    private String opportunityType;
    private String tags;
    private String addedAt;
    private boolean bookmarked;
    private boolean featured;
    private boolean published;
    private boolean archived;
    private boolean closedOverride;

    public ScholarshipItem(String id, String title, String institution, String degreeLevel,
                           String deadline, String applyUrl, String description,
                           String location, boolean mastercardFoundation, String category) {
        this(id, title, institution, degreeLevel, deadline, applyUrl, description, location,
                mastercardFoundation, category, "", "", "", "Scholarship", "", "", false, false, true, false);
    }

    public ScholarshipItem(String id, String title, String institution, String degreeLevel,
                           String deadline, String applyUrl, String description,
                           String location, boolean mastercardFoundation, String category,
                           String eligibility, String field, String funding, String opportunityType,
                           String tags, String addedAt, boolean bookmarked, boolean featured,
                           boolean published, boolean archived) {
        this(id, title, institution, degreeLevel, deadline, applyUrl, description, location,
                mastercardFoundation, category, eligibility, field, funding, opportunityType,
                tags, addedAt, bookmarked, featured, published, archived, false);
    }

    public ScholarshipItem(String id, String title, String institution, String degreeLevel,
                           String deadline, String applyUrl, String description,
                           String location, boolean mastercardFoundation, String category,
                           String eligibility, String field, String funding, String opportunityType,
                           String tags, String addedAt, boolean bookmarked, boolean featured,
                           boolean published, boolean archived, boolean closedOverride) {
        this.id = id;
        this.title = title;
        this.institution = institution;
        this.degreeLevel = degreeLevel;
        this.deadline = deadline;
        this.applyUrl = applyUrl;
        this.description = description;
        this.location = location;
        this.mastercardFoundation = mastercardFoundation;
        this.category = category;
        this.eligibility = eligibility;
        this.field = field;
        this.funding = funding;
        this.opportunityType = opportunityType;
        this.tags = tags;
        this.addedAt = addedAt;
        this.bookmarked = bookmarked;
        this.featured = featured;
        this.published = published;
        this.archived = archived;
        this.closedOverride = closedOverride;
    }

    public String getComputedStatus() {
        if (closedOverride) {
            return OpportunityStatus.CLOSED;
        }
        return OpportunityStatus.from(deadline);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    public String getDegreeLevel() { return degreeLevel; }
    public void setDegreeLevel(String degreeLevel) { this.degreeLevel = degreeLevel; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getApplyUrl() { return applyUrl; }
    public void setApplyUrl(String applyUrl) { this.applyUrl = applyUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public boolean isMastercardFoundation() { return mastercardFoundation; }
    public void setMastercardFoundation(boolean mastercardFoundation) { this.mastercardFoundation = mastercardFoundation; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getEligibility() { return eligibility; }
    public void setEligibility(String eligibility) { this.eligibility = eligibility; }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }

    public String getFunding() { return funding; }
    public void setFunding(String funding) { this.funding = funding; }

    public String getOpportunityType() { return opportunityType; }
    public void setOpportunityType(String opportunityType) { this.opportunityType = opportunityType; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getAddedAt() { return addedAt; }
    public void setAddedAt(String addedAt) { this.addedAt = addedAt; }

    public boolean isBookmarked() { return bookmarked; }
    public void setBookmarked(boolean bookmarked) { this.bookmarked = bookmarked; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    public boolean isClosedOverride() { return closedOverride; }
    public void setClosedOverride(boolean closedOverride) { this.closedOverride = closedOverride; }
}
