package com.tap.dao.impl;

import com.tap.dao.DAOException;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/** Shared helpers for the DAO implementations. */
abstract class BaseDAO {
    static void bind(PreparedStatement ps, List<Object> args) throws SQLException {
        for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
    }

    static DAOException wrap(String what, SQLException e) { return new DAOException(what + " failed: " + e.getMessage(), e); }

    static int safePage(int page) { return Math.max(1, page); }
    static int safeSize(int size) { return Math.min(50, Math.max(1, size)); }
}
