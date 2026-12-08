package com.tap.dao.impl;

import com.tap.dao.PostDAO;
import com.tap.model.Page;
import com.tap.model.Post;
import com.tap.util.DBConnection;
import com.tap.util.Text;
import java.sql.*;
import java.util.*;

public class PostDAOImpl extends BaseDAO implements PostDAO {

    /** Columns for list pages: only the first 1500 characters of the body are fetched. */
    private static final String LIST_COLS =
            "p.id, p.author_id, u.name AS author_name, u.avatar_url AS author_avatar, p.title, "
          + "SUBSTRING(p.content, 1, 1500) AS content, CHAR_LENGTH(p.content) AS content_len, p.cover_url, p.published, p.views, "
          + "p.created_at, p.updated_at, p.published_at, "
          + "(SELECT COUNT(*) FROM post_likes l WHERE l.post_id = p.id) AS likes, "
          + "(SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comment_count";

    private static final String FROM_POSTS = " FROM posts p JOIN users u ON u.id = p.author_id ";

    private static Post map(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setId(rs.getLong("id"));
        p.setAuthorId(rs.getLong("author_id"));
        p.setAuthorName(rs.getString("author_name"));
        p.setAuthorAvatar(rs.getString("author_avatar"));
        p.setTitle(rs.getString("title"));
        p.setContent(rs.getString("content"));
        p.setContentLength(rs.getInt("content_len"));
        p.setCoverUrl(rs.getString("cover_url"));
        p.setPublished(rs.getBoolean("published"));
        p.setViews(rs.getInt("views"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));
        p.setPublishedAt(rs.getTimestamp("published_at"));
        p.setLikes(rs.getInt("likes"));
        p.setCommentCount(rs.getInt("comment_count"));
        return p;
    }

    // ------------------------------------------------------------------ lists

    @Override
    public Page<Post> listPublished(String q, String tag, long authorId, int page, int size) {
        return listPublished(q, tag, authorId, 0, page, size);
    }

    @Override
    public Page<Post> listFollowing(String q, String tag, long followerId, int page, int size) {
        if (followerId <= 0) return Page.empty(safePage(page), safeSize(size));
        return listPublished(q, tag, 0, followerId, page, size);
    }

    private Page<Post> listPublished(String q, String tag, long authorId, long followerId, int page, int size) {
        boolean hasQuery = q != null && !q.isBlank();
        List<String> words = Text.tokens(q);
        if (hasQuery && words.isEmpty()) return Page.empty(safePage(page), safeSize(size));
        // FULLTEXT needs words of 3+ letters (InnoDB default); otherwise, or when it finds nothing, fall back to LIKE.
        boolean fulltextOk = !words.isEmpty() && words.stream().allMatch(w -> w.length() >= 3);
        Page<Post> res = search(words, tag, authorId, followerId, page, size, fulltextOk);
        if (fulltextOk && res.getTotal() == 0) res = search(words, tag, authorId, followerId, page, size, false);
        return res;
    }

    private Page<Post> search(List<String> words, String tag, long authorId, long followerId, int page, int size, boolean fulltext) {
        StringBuilder where = new StringBuilder(" WHERE p.published = 1");
        List<Object> args = new ArrayList<>();
        if (authorId > 0) { where.append(" AND p.author_id = ?"); args.add(authorId); }
        if (followerId > 0) {
            where.append(" AND EXISTS (SELECT 1 FROM follows f WHERE f.follower_id = ? AND f.followed_id = p.author_id)");
            args.add(followerId);
        }
        if (tag != null && !tag.isEmpty()) {
            where.append(" AND EXISTS (SELECT 1 FROM post_tags pt JOIN tags t ON t.id = pt.tag_id WHERE pt.post_id = p.id AND t.name = ?)");
            args.add(tag);
        }
        if (!words.isEmpty()) {
            if (fulltext) {
                // +java +hash*  => every word must match, the last one may be a word beginning
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < words.size(); i++) b.append('+').append(words.get(i)).append(i == words.size() - 1 ? "*" : " ");
                where.append(" AND to_tsvector('english', p.title || ' ' || p.content) @@ plainto_tsquery('english', ?)");
                args.add(b.toString());
            } else {
                for (String w : words) { where.append(" AND (p.title LIKE ? OR p.content LIKE ?)"); args.add("%" + w + "%"); args.add("%" + w + "%"); }
            }
        }
        return page(FROM_POSTS + where, args, "p.published_at DESC, p.id DESC", page, size);
    }

    @Override
    public Page<Post> listByAuthor(long authorId, int page, int size) {
        return page(FROM_POSTS + " WHERE p.author_id = ?", List.of(authorId), "p.created_at DESC, p.id DESC", page, size);
    }

    @Override
    public Page<Post> listBookmarked(long userId, int page, int size) {
        String from = " FROM bookmarks b JOIN posts p ON p.id = b.post_id JOIN users u ON u.id = p.author_id "
                    + " WHERE b.user_id = ? AND (p.published = 1 OR p.author_id = ?)";
        return page(from, List.of(userId, userId), "b.created_at DESC, p.id DESC", page, size);
    }

    @Override
    public Page<Post> listAll(int page, int size) {
        return page(FROM_POSTS, List.of(), "p.created_at DESC, p.id DESC", page, size);
    }

    /** Runs a COUNT(*) and a LIMIT/OFFSET query over the same FROM/WHERE, then loads tags for the page in one query. */
    private Page<Post> page(String fromWhere, List<Object> args, String orderBy, int page, int size) {
        page = safePage(page); size = safeSize(size);
        try (Connection c = DBConnection.getConnection()) {
            long total;
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) " + fromWhere)) {
                bind(ps, args);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); total = rs.getLong(1); }
            }
            List<Post> posts = new ArrayList<>();
            if (total > 0) {
                List<Object> a = new ArrayList<>(args);
                a.add(size); a.add((page - 1) * size);
                try (PreparedStatement ps = c.prepareStatement("SELECT " + LIST_COLS + fromWhere + " ORDER BY " + orderBy + " LIMIT ? OFFSET ?")) {
                    bind(ps, a);
                    try (ResultSet rs = ps.executeQuery()) { while (rs.next()) posts.add(map(rs)); }
                }
                attachTags(c, posts);
            }
            return new Page<>(posts, page, size, total);
        } catch (SQLException e) { throw wrap("list posts", e); }
    }

    /** One query for all tags of the posts on this page (avoids one query per post). */
    private static void attachTags(Connection c, List<Post> posts) throws SQLException {
        if (posts.isEmpty()) return;
        Map<Long, Post> byId = new HashMap<>();
        StringBuilder in = new StringBuilder();
        for (Post p : posts) { byId.put(p.getId(), p); in.append(in.length() == 0 ? "?" : ",?"); }
        String sql = "SELECT pt.post_id, t.name FROM post_tags pt JOIN tags t ON t.id = pt.tag_id WHERE pt.post_id IN (" + in + ") ORDER BY t.name";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            for (Post p : posts) ps.setLong(i++, p.getId());
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) byId.get(rs.getLong(1)).getTags().add(rs.getString(2)); }
        }
    }

    // ------------------------------------------------------------------ single post

    @Override
    public Post findById(long id, long viewerId) {
        String sql = "SELECT p.id, p.author_id, u.name AS author_name, u.avatar_url AS author_avatar, p.title, p.content, "
                + "CHAR_LENGTH(p.content) AS content_len, p.cover_url, p.published, p.views, p.created_at, p.updated_at, p.published_at, "
                + "(SELECT COUNT(*) FROM post_likes l WHERE l.post_id = p.id) AS likes, "
                + "(SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comment_count, "
                + "EXISTS (SELECT 1 FROM post_likes l WHERE l.post_id = p.id AND l.user_id = ?) AS liked_by_me, "
                + "EXISTS (SELECT 1 FROM bookmarks b WHERE b.post_id = p.id AND b.user_id = ?) AS bookmarked "
                + FROM_POSTS + "WHERE p.id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, viewerId); ps.setLong(2, viewerId); ps.setLong(3, id);
            Post p;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                p = map(rs);
                p.setLikedByMe(rs.getBoolean("liked_by_me"));
                p.setBookmarked(rs.getBoolean("bookmarked"));
            }
            attachTags(c, List.of(p));
            return p;
        } catch (SQLException e) { throw wrap("find post", e); }
    }

    // ------------------------------------------------------------------ writes (transactions)

    @Override
    public long create(Post p, List<String> tags) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                long id;
                String sql = "INSERT INTO posts (author_id, title, content, cover_url, published, published_at) "
                           + "VALUES (?, ?, ?, ?, ?, CASE WHEN ? = 1 THEN NOW() ELSE NULL END)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    int pub = p.isPublished() ? 1 : 0;
                    ps.setLong(1, p.getAuthorId()); ps.setString(2, p.getTitle()); ps.setString(3, p.getContent());
                    ps.setString(4, p.getCoverUrl()); ps.setInt(5, pub); ps.setInt(6, pub);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getLong(1); }
                }
                replaceTags(c, id, tags);
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw wrap("create post", e); }
    }

    @Override
    public void update(Post p, List<String> tags) {
        // published_at is set when a post goes public (or public again), cleared when it becomes a draft, kept otherwise.
        String sql = "UPDATE posts SET title = ?, content = ?, cover_url = ?, "
                   + "published_at = CASE WHEN ? = 1 AND published = 0 THEN NOW() WHEN ? = 0 THEN NULL ELSE published_at END, "
                   + "published = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    int pub = p.isPublished() ? 1 : 0;
                    ps.setString(1, p.getTitle()); ps.setString(2, p.getContent()); ps.setString(3, p.getCoverUrl());
                    ps.setInt(4, pub); ps.setInt(5, pub); ps.setInt(6, pub); ps.setLong(7, p.getId());
                    ps.executeUpdate();
                }
                replaceTags(c, p.getId(), tags);
                dropUnusedTags(c);
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw wrap("update post", e); }
    }

    private static void replaceTags(Connection c, long postId, List<String> tags) throws SQLException {
        try (PreparedStatement del = c.prepareStatement("DELETE FROM post_tags WHERE post_id = ?")) { del.setLong(1, postId); del.executeUpdate(); }
        for (String t : tags) {
            try (PreparedStatement ins = c.prepareStatement("INSERT INTO tags (name) VALUES (?) ON CONFLICT (name) DO NOTHING")) { ins.setString(1, t); ins.executeUpdate(); }
            try (PreparedStatement link = c.prepareStatement("INSERT INTO post_tags (post_id, tag_id) SELECT ?, id FROM tags WHERE name = ?")) {
                link.setLong(1, postId); link.setString(2, t); link.executeUpdate();
            }
        }
    }

    private static void dropUnusedTags(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) { st.executeUpdate("DELETE FROM tags WHERE id NOT IN (SELECT tag_id FROM post_tags)"); }
    }

    @Override
    public boolean delete(long id) {
        try (Connection c = DBConnection.getConnection()) {
            boolean gone;
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM posts WHERE id = ?")) { ps.setLong(1, id); gone = ps.executeUpdate() > 0; }
            dropUnusedTags(c);
            return gone;                      // comments, likes, bookmarks and tag links cascade
        } catch (SQLException e) { throw wrap("delete post", e); }
    }

    @Override
    public void incrementViews(long id) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE posts SET views = views + 1 WHERE id = ? AND published = 1")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw wrap("increment views", e); }
    }
}
