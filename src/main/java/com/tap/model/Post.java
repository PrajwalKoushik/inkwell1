package com.tap.model;

import com.tap.util.Text;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** A row of the posts table plus the author's name and a few counters read in the same query. */
public class Post {
    private long id;
    private long authorId;
    private String authorName;
    private String authorAvatar = "";
    private String title;
    private String content = "";       // full Markdown on the detail page, first 1500 characters in lists
    private int contentLength;
    private String coverUrl = "";
    private boolean published;
    private int views;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Timestamp publishedAt;
    private int likes;
    private int commentCount;
    private boolean likedByMe;
    private boolean bookmarked;
    private List<String> tags = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getAuthorId() { return authorId; }
    public void setAuthorId(long authorId) { this.authorId = authorId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getAuthorAvatar() { return authorAvatar; }
    public void setAuthorAvatar(String authorAvatar) { this.authorAvatar = authorAvatar; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getContentLength() { return contentLength; }
    public void setContentLength(int contentLength) { this.contentLength = contentLength; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
    public int getViews() { return views; }
    public void setViews(int views) { this.views = views; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public Timestamp getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Timestamp publishedAt) { this.publishedAt = publishedAt; }
    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }
    public boolean isLikedByMe() { return likedByMe; }
    public void setLikedByMe(boolean likedByMe) { this.likedByMe = likedByMe; }
    public boolean isBookmarked() { return bookmarked; }
    public void setBookmarked(boolean bookmarked) { this.bookmarked = bookmarked; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    // ---- derived values used by the JSPs ----
    public String getExcerpt() { return Text.excerpt(content); }
    public int getReadMins() { return Text.readMins(contentLength); }
    /** When the post is shown in lists: publish time, or creation time for drafts. */
    public Timestamp getDisplayDate() { return publishedAt != null ? publishedAt : createdAt; }
    public boolean isEdited() { return updatedAt != null && createdAt != null && updatedAt.getTime() - createdAt.getTime() > 60_000; }
    public String getTagsCsv() { return String.join(", ", tags); }
}
