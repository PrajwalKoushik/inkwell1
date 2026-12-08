package com.tap.dao.impl;

import com.tap.dao.TagDAO;
import com.tap.model.TagCount;
import com.tap.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TagDAOImpl extends BaseDAO implements TagDAO {
    @Override
    public List<TagCount> top(int limit) {
        String sql = "SELECT t.name, COUNT(*) AS n FROM tags t "
                + "JOIN post_tags pt ON pt.tag_id = t.id "
                + "JOIN posts p ON p.id = pt.post_id AND p.published = 1 "
                + "GROUP BY t.id, t.name ORDER BY n DESC, t.name LIMIT ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.min(100, Math.max(1, limit)));
            List<TagCount> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(new TagCount(rs.getString("name"), rs.getInt("n"))); }
            return out;
        } catch (SQLException e) { throw wrap("top tags", e); }
    }
}
