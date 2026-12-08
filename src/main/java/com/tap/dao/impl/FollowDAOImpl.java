package com.tap.dao.impl;

import com.tap.dao.FollowDAO;
import com.tap.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FollowDAOImpl extends BaseDAO implements FollowDAO {
    @Override
    public void follow(long followerId, long followedId) {
        if (followerId <= 0 || followedId <= 0 || followerId == followedId) {
            throw new IllegalArgumentException("You cannot follow that account.");
        }
        String sql = "INSERT INTO follows (follower_id, followed_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, followerId);
            ps.setLong(2, followedId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("follow user", e);
        }
    }

    @Override
    public void unfollow(long followerId, long followedId) {
        String sql = "DELETE FROM follows WHERE follower_id = ? AND followed_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, followerId);
            ps.setLong(2, followedId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("unfollow user", e);
        }
    }

    @Override
    public boolean isFollowing(long followerId, long followedId) {
        String sql = "SELECT 1 FROM follows WHERE follower_id = ? AND followed_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, followerId);
            ps.setLong(2, followedId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("check follow", e);
        }
    }

    @Override
    public int countFollowers(long userId) {
        return count("followed_id", userId);
    }

    @Override
    public int countFollowing(long userId) {
        return count("follower_id", userId);
    }

    private int count(String column, long userId) {
        String sql = "SELECT COUNT(*) FROM follows WHERE " + column + " = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw wrap("count follows", e);
        }
    }
}
