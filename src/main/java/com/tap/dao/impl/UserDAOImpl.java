package com.tap.dao.impl;

import com.tap.dao.DuplicateEmailException;
import com.tap.dao.UserDAO;
import com.tap.model.Page;
import com.tap.model.User;
import com.tap.model.UserStats;
import com.tap.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl extends BaseDAO implements UserDAO {

    private static final String COLS = "id, name, email, password_hash, role, bio, avatar_url, created_at";

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setBio(rs.getString("bio"));
        u.setAvatarUrl(rs.getString("avatar_url"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }

    @Override
    public User findById(long id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM users WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw wrap("findById", e); }
    }

    @Override
    public User findByEmail(String email) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw wrap("findByEmail", e); }
    }

    @Override
    public long create(User u) {
        String sql = "INSERT INTO users (name, email, password_hash, role, bio, avatar_url) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getBio());
            ps.setString(6, u.getAvatarUrl());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) throw new DuplicateEmailException();
            throw wrap("create user", e);
        }
    }

    @Override
    public void updateProfile(long id, String name, String bio, String avatarUrl) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET name = ?, bio = ?, avatar_url = ? WHERE id = ?")) {
            ps.setString(1, name); ps.setString(2, bio); ps.setString(3, avatarUrl); ps.setLong(4, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap("updateProfile", e); }
    }

    @Override
    public boolean updateRole(long id, String role) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET role = ? WHERE id = ?")) {
            ps.setString(1, role); ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw wrap("updateRole", e); }
    }

    @Override
    public boolean delete(long id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;     // posts, comments, likes, bookmarks go too (ON DELETE CASCADE)
        } catch (SQLException e) { throw wrap("delete user", e); }
    }

    @Override
    public Page<User> list(int page, int size) {
        page = safePage(page); size = safeSize(size);
        String sql = "SELECT u.id, u.name, u.email, u.password_hash, u.role, u.bio, u.avatar_url, u.created_at, "
                + "(SELECT COUNT(*) FROM posts p WHERE p.author_id = u.id) AS post_count "
                + "FROM users u ORDER BY u.created_at, u.id LIMIT ? OFFSET ?";
        try (Connection c = DBConnection.getConnection()) {
            int total = count(c);
            List<User> out = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, size); ps.setInt(2, (page - 1) * size);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) { User u = map(rs); u.setPostCount(rs.getInt("post_count")); u.setPasswordHash(null); out.add(u); }
                }
            }
            return new Page<>(out, page, size, total);
        } catch (SQLException e) { throw wrap("list users", e); }
    }

    private static int count(Connection c) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) { rs.next(); return rs.getInt(1); }
    }

    @Override
    public int count() {
        try (Connection c = DBConnection.getConnection()) { return count(c); }
        catch (SQLException e) { throw wrap("count users", e); }
    }

    @Override
    public UserStats stats(long userId) {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM posts WHERE author_id = ? AND published = 1) AS posts, "
                + "(SELECT COUNT(*) FROM posts WHERE author_id = ? AND published = 0) AS drafts, "
                + "(SELECT COUNT(*) FROM comments c JOIN posts p ON p.id = c.post_id WHERE p.author_id = ?) AS comments, "
                + "(SELECT COUNT(*) FROM post_likes l JOIN posts p ON p.id = l.post_id WHERE p.author_id = ?) AS likes";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setLong(i, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                UserStats s = new UserStats();
                s.setPosts(rs.getInt("posts")); s.setDrafts(rs.getInt("drafts"));
                s.setComments(rs.getInt("comments")); s.setLikes(rs.getInt("likes"));
                return s;
            }
        } catch (SQLException e) { throw wrap("user stats", e); }
    }

    @Override
    public UserStats siteStats() {
        String sql = "SELECT (SELECT COUNT(*) FROM users) AS users, (SELECT COUNT(*) FROM posts) AS posts, (SELECT COUNT(*) FROM comments) AS comments";
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            UserStats s = new UserStats();
            s.setUsers(rs.getInt("users")); s.setPosts(rs.getInt("posts")); s.setComments(rs.getInt("comments"));
            return s;
        } catch (SQLException e) { throw wrap("site stats", e); }
    }
}
