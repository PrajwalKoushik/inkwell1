package com.tap.model;

import java.sql.Timestamp;

/** A row of the users table. passwordHash is never put into the session or shown on a page. */
public class User {
    private long id;
    private String name;
    private String email;
    private String passwordHash;
    private String role = "user";
    private String bio = "";
    private String avatarUrl = "";
    private Timestamp createdAt;
    private int postCount;           // filled by the admin list only

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public int getPostCount() { return postCount; }
    public void setPostCount(int postCount) { this.postCount = postCount; }
    public boolean isAdmin() { return "admin".equals(role); }

    /** Copy that is safe to keep in the session (no password hash). */
    public User forSession() {
        User u = new User();
        u.id = id; u.name = name; u.email = email; u.role = role; u.bio = bio; u.avatarUrl = avatarUrl; u.createdAt = createdAt;
        return u;
    }
}
