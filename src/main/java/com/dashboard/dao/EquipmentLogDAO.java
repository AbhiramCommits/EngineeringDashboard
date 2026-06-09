package com.dashboard.dao;

import com.dashboard.model.EquipmentLog;
import com.dashboard.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EquipmentLogDAO {

    public int insertLog(EquipmentLog log) {
        String sql = "INSERT INTO equipment_logs (device_id, event_type, description, severity, timestamp) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, log.getDeviceId());
            pstmt.setString(2, log.getEventType());
            pstmt.setString(3, log.getDescription());
            pstmt.setString(4, log.getSeverity());
            pstmt.setString(5, log.getTimestamp().toString());
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<EquipmentLog> getAllLogs() {
        List<EquipmentLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM equipment_logs ORDER BY timestamp DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                logs.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public List<EquipmentLog> getLogsByDevice(String deviceId) {
        List<EquipmentLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM equipment_logs WHERE device_id = ? ORDER BY timestamp DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, deviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public List<EquipmentLog> getLogsBySeverity(String severity) {
        List<EquipmentLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM equipment_logs WHERE severity = ? ORDER BY timestamp DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, severity);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public boolean deleteLog(int id) {
        String sql = "DELETE FROM equipment_logs WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private EquipmentLog mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String deviceId = rs.getString("device_id");
        String eventType = rs.getString("event_type");
        String description = rs.getString("description");
        String severity = rs.getString("severity");
        LocalDateTime timestamp = LocalDateTime.parse(rs.getString("timestamp"));
        return new EquipmentLog(id, deviceId, eventType, description, severity, timestamp);
    }
}
