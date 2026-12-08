package com.tap.dao.impl;

import com.tap.dao.CommentDAO;
import com.tap.model.Comment;
import com.tap.util.DBConnection;
import java.sql.*;
import java.util.*;

public class CommentDAOImpl extends BaseDAO implements CommentDAO {

    @Override
    public long add(long postId, long authorId, long parentId, String body) {
        try (Connection c = DBConnection.getConnection()) {
            Long parent = null;
            if (parentId > 0) {
                try (PreparedStatement ps = c.prepareStatement("SELECT post_id, parent_id FROM comments WHERE id = ?")) {
                    ps.setLong(1, parentId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getLong("post_id") != postId) throw new IllegalArgumentException("The comment you are replying to no longer exists.");
                        long grand = rs.getLong("parent_id");
                        parent = rs.wasNull() ? parentId : grand;     // a reply to a reply joins the top-level thread
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO comments (post_id, author_id, parent_id, body) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, postId); ps.setLong(2, authorId);
                if (parent == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, parent);
                ps.setString(4, body);
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getLong(1); }
            }
        } catch (SQLException e) { throw wrap("add comment", e); }
    }

    @Override
    public List<Comment> threads(long postId) {
        String sql = "SELECT c.id, c.post_id, c.author_id, u.name AS author_name, u.avatar_url AS author_avatar, c.parent_id, c.body, c.created_at "
                   + "FROM comments c JOIN users u ON u.id = c.author_id WHERE c.post_id = ? ORDER BY c.created_at, c.id";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, postId);
            List<Comment> top = new ArrayList<>();
            Map<Long, Comment> byId = new HashMap<>();
            List<Comment> replies = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comment m = map(rs);
                    byId.put(m.getId(), m);
                    if (m.getParentId() == 0) top.add(m); else replies.add(m);
                }
            }
            for (Comment r : replies) { Comment parent = byId.get(r.getParentId()); if (parent != null) parent.getReplies().add(r); }
            return top;
        } catch (SQLException e) { throw wrap("comment threads", e); }
    }

    @Override
    public Comment findById(long id) {
        String sql = "SELECT c.id, c.post_id, c.author_id, u.name AS author_name, u.avatar_url AS author_avatar, c.parent_id, c.body, c.created_at, p.author_id AS post_author_id "
                   + "FROM comments c JOIN users u ON u.id = c.author_id JOIN posts p ON p.id = c.post_id WHERE c.id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Comment m = map(rs);
                m.setPostAuthorId(rs.getLong("post_author_id"));
                return m;
            }
        } catch (SQLException e) { throw wrap("find comment", e); }
    }

    @Override
    public boolean delete(long id) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM comments WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw wrap("delete comment", e); }
    }

    private static Comment map(ResultSet rs) throws SQLException {
        Comment m = new Comment();
        m.setId(rs.getLong("id"));
        m.setPostId(rs.getLong("post_id"));
        m.setAuthorId(rs.getLong("author_id"));
        m.setAuthorName(rs.getString("author_name"));
        m.setAuthorAvatar(rs.getString("author_avatar"));
        m.setParentId(rs.getLong("parent_id"));      // NULL -> 0
        m.setBody(rs.getString("body"));
        m.setCreatedAt(rs.getTimestamp("created_at"));
        return m;
    }
}
