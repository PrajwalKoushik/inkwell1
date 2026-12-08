package com.tap.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.naming.InitialContext;
import javax.sql.DataSource;

/**
 * One place that knows how to open a database connection.
 *
 * Settings come from db.properties (on the classpath). Environment variables win over the file,
 * so you can change them without rebuilding:
 *   INKWELL_DB_URL, INKWELL_DB_USER, INKWELL_DB_PASSWORD, INKWELL_DB_DRIVER, INKWELL_DB_JNDI
 *
 * If a JNDI name is configured (for example java:comp/env/jdbc/inkwell) the connection pool defined
 * in Tomcat's context.xml is used; otherwise plain DriverManager connections are opened.
 */
public final class DBConnection {
    private static final Properties P = new Properties();
    private static DataSource pool;       // only used when a JNDI name is set
    private static boolean poolLooked;

    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) P.load(in);
        } catch (Exception ignored) { /* defaults below */ }
        String driver = get("db.driver", "INKWELL_DB_DRIVER", "com.mysql.cj.jdbc.Driver");
        try { Class.forName(driver); } catch (ClassNotFoundException e) {
            System.err.println("[Inkwell] JDBC driver not found: " + driver + ". Put mysql-connector-j in WEB-INF/lib.");
        }
    }

    private DBConnection() {}

    private static String get(String key, String env, String def) {
        String v = System.getenv(env);
        if (v != null && !v.isEmpty()) return v;
        return P.getProperty(key, def);
    }

    public static Connection getConnection() throws SQLException {
        String jndi = get("db.jndi", "INKWELL_DB_JNDI", "");
        if (!jndi.isEmpty()) {
            if (!poolLooked) {
                synchronized (DBConnection.class) {
                    if (!poolLooked) {
                        try { pool = (DataSource) new InitialContext().lookup(jndi); }
                        catch (Exception e) { System.err.println("[Inkwell] JNDI lookup failed for " + jndi + ": " + e.getMessage()); }
                        poolLooked = true;
                    }
                }
            }
            if (pool != null) return pool.getConnection();
        }
        return DriverManager.getConnection(
                get("db.url", "INKWELL_DB_URL", "jdbc:mysql://localhost:3306/inkwell_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8"),
                get("db.user", "INKWELL_DB_USER", "root"),
                get("db.password", "INKWELL_DB_PASSWORD", ""));
    }
}
