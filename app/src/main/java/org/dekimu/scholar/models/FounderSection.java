package org.dekimu.scholar.models;

/** Editorial section for the founder documentary. Text is sourced, never invented. */
public class FounderSection {
    private final String id;
    private final String title;
    private final String body;

    public FounderSection(String id, String title, String body) {
        this.id = id;
        this.title = title;
        this.body = body;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
}
