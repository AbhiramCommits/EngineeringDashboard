package com.dashboard.dao;

import com.dashboard.model.EquipmentLog;
import com.dashboard.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EquipmentLogDAO {

    public List<EquipmentLog> findAll() {
        List<EquipmentLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM equipment_log ORDER BY timestamp DESC";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                logs.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public void insert(EquipmentLog log) {
        String sql = "INSERT INTO equipment_log (device_id, event_type, description, severity, timestamp) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, log.getDeviceId());
            pstmt.setString(2, log.getEventType());
            pstmt.setString(3, log.getDescription());
            pstmt.setString(4, log.getSeverity());
            pstmt.setTimestamp(5, Timestamp.valueOf(log.getTimestamp()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private EquipmentLog mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String deviceId = rs.getString("device_id");
        String eventType = rs.getString("event_type");
        String description = rs.getString("description");
        String severity = rs.getString("severity");
        LocalDateTime timestamp = rs.getTimestamp("timestamp").toLocalDateTime();
        return new EquipmentLog(id, deviceId, eventType, description, severity, timestamp);
    }
}
