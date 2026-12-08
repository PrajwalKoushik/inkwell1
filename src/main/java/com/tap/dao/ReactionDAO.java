package com.tap.dao;

public interface ReactionDAO {
    void like(long postId, long userId);
    void unlike(long postId, long userId);
    void bookmark(long postId, long userId);
    void unbookmark(long postId, long userId);
}
