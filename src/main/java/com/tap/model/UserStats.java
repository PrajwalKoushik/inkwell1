package com.tap.model;

/** Numbers shown on a dashboard (or, with users/posts/comments, on the admin page). */
public class UserStats {
    private int posts, drafts, comments, likes;
    private int users;
    public int getPosts() { return posts; }
    public void setPosts(int posts) { this.posts = posts; }
    public int getDrafts() { return drafts; }
    public void setDrafts(int drafts) { this.drafts = drafts; }
    public int getComments() { return comments; }
    public void setComments(int comments) { this.comments = comments; }
    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
    public int getUsers() { return users; }
    public void setUsers(int users) { this.users = users; }
}
