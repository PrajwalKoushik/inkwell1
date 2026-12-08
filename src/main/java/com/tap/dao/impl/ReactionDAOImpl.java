package com.tap.dao.impl;

import com.tap.dao.ReactionDAO;
import com.tap.util.DBConnection;
import java.sql.*;

public class ReactionDAOImpl extends BaseDAO implements ReactionDAO {

    private void run(String what, String sql, long a, long b) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, a); ps.setLong(2, b);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap(what, e); }
    }

    // INSERT IGNORE + composite primary key = a user can like or save a post only once.
    @Override public void like(long postId, long userId) {
        run("like", "INSERT INTO post_likes (user_id, post_id) SELECT ?, id FROM posts WHERE id = ? AND published = 1 ON CONFLICT DO NOTHING", userId, postId);
    }
    @Override public void unlike(long postId, long userId) {
        run("unlike", "DELETE FROM post_likes WHERE post_id = ? AND user_id = ?", postId, userId);
    }
    @Override public void bookmark(long postId, long userId) {
        // a draft can only be saved by its own author
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO bookmarks (user_id, post_id) SELECT ?, id FROM posts WHERE id = ? AND (published = 1 OR author_id = ?) ON CONFLICT DO NOTHING")) {
            ps.setLong(1, userId); ps.setLong(2, postId); ps.setLong(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap("bookmark", e); }
    }
    @Override public void unbookmark(long postId, long userId) {
        run("unbookmark", "DELETE FROM bookmarks WHERE post_id = ? AND user_id = ?", postId, userId);
    }
}
