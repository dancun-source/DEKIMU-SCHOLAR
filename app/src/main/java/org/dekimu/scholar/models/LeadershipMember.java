package org.dekimu.scholar.models;

public class LeadershipMember {
    private final String role;
    private final String name;
    private final String statement;
    private final String contact;
    private final int imageResId;

    public LeadershipMember(String role, String name, String statement, String contact) {
        this(role, name, statement, contact, 0);
    }

    public LeadershipMember(String role, String name, String statement, String contact, int imageResId) {
        this.role = role;
        this.name = name;
        this.statement = statement;
        this.contact = contact;
        this.imageResId = imageResId;
    }

    public String getRole() { return role; }
    public String getName() { return name; }
    public String getStatement() { return statement; }
    public String getContact() { return contact; }
    public int getImageResId() { return imageResId; }
}
