package com.tap.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** A comment. Replies are one level deep: a top-level comment holds its replies in {@link #replies}. */
public class Comment {
    private long id;
    private long postId;
    private long authorId;
    private String authorName;
    private String authorAvatar = "";
    private long parentId;               // 0 = top level
    private String body;
    private Timestamp createdAt;
    private long postAuthorId;           // filled by findById for permission checks
    private List<Comment> replies = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getPostId() { return postId; }
    public void setPostId(long postId) { this.postId = postId; }
    public long getAuthorId() { return authorId; }
    public void setAuthorId(long authorId) { this.authorId = authorId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getAuthorAvatar() { return authorAvatar; }
    public void setAuthorAvatar(String authorAvatar) { this.authorAvatar = authorAvatar; }
    public long getParentId() { return parentId; }
    public void setParentId(long parentId) { this.parentId = parentId; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public long getPostAuthorId() { return postAuthorId; }
    public void setPostAuthorId(long postAuthorId) { this.postAuthorId = postAuthorId; }
    public List<Comment> getReplies() { return replies; }
    public void setReplies(List<Comment> replies) { this.replies = replies; }
}
