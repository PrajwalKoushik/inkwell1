package com.tap.dao;

public interface FollowDAO {
    void follow(long followerId, long followedId);
    void unfollow(long followerId, long followedId);
    boolean isFollowing(long followerId, long followedId);
    int countFollowers(long userId);
    int countFollowing(long userId);
}
