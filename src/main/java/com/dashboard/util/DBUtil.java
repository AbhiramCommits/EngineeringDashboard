package com.dashboard.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {

    private static final String DB_URL = "jdbc:sqlite:engineering.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDB() {
        String sql = "CREATE TABLE IF NOT EXISTS equipment_logs ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "device_id TEXT, "
                + "event_type TEXT, "
                + "description TEXT, "
                + "severity TEXT NOT NULL CHECK(severity IN ('LOW','MEDIUM','HIGH','CRITICAL')), "
                + "timestamp TEXT"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
