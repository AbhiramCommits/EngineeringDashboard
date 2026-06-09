package com.dashboard;

import com.dashboard.dao.EquipmentLogDAO;
import com.dashboard.model.EquipmentLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EquipmentLogDAOTest {

    private Connection connection;
    private EquipmentLogDAO dao;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS equipment_logs ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "device_id TEXT, "
                    + "event_type TEXT, "
                    + "description TEXT, "
                    + "severity TEXT NOT NULL CHECK(severity IN ('LOW','MEDIUM','HIGH','CRITICAL')), "
                    + "timestamp TEXT"
                    + ");");
        }
        dao = new EquipmentLogDAO(connection);
    }

    @Test
    void test_insertLog_returnsGeneratedId() {
        EquipmentLog log = new EquipmentLog(0, "PU-001", "STARTUP", "Boot sequence", "LOW", LocalDateTime.now());
        int id = dao.insertLog(log);
        assertTrue(id > 0);
    }

    @Test
    void test_getAllLogs_emptyOnStart() {
        assertTrue(dao.getAllLogs().isEmpty());
    }

    @Test
    void test_getAllLogs_returnsInsertedRecords() {
        LocalDateTime now = LocalDateTime.now();
        dao.insertLog(new EquipmentLog(0, "PU-001", "STARTUP", "A", "LOW", now.minusHours(3)));
        dao.insertLog(new EquipmentLog(0, "PU-002", "SHUTDOWN", "B", "MEDIUM", now.minusHours(2)));
        dao.insertLog(new EquipmentLog(0, "PU-003", "RESTART", "C", "HIGH", now.minusHours(1)));
        assertEquals(3, dao.getAllLogs().size());
    }

    @Test
    void test_getLogsByDevice_filters() {
        LocalDateTime now = LocalDateTime.now();
        dao.insertLog(new EquipmentLog(0, "PU-001", "STARTUP", "A", "LOW", now.minusHours(2)));
        dao.insertLog(new EquipmentLog(0, "PU-001", "SHUTDOWN", "B", "MEDIUM", now.minusHours(1)));
        dao.insertLog(new EquipmentLog(0, "PU-002", "STARTUP", "C", "LOW", now));
        assertEquals(2, dao.getLogsByDevice("PU-001").size());
        assertEquals(1, dao.getLogsByDevice("PU-002").size());
    }

    @Test
    void test_getLogsBySeverity_filters() {
        LocalDateTime now = LocalDateTime.now();
        dao.insertLog(new EquipmentLog(0, "PU-001", "STARTUP", "A", "LOW", now.minusHours(3)));
        dao.insertLog(new EquipmentLog(0, "PU-001", "ERROR", "B", "HIGH", now.minusHours(2)));
        dao.insertLog(new EquipmentLog(0, "PU-002", "ERROR", "C", "HIGH", now.minusHours(1)));
        dao.insertLog(new EquipmentLog(0, "PU-003", "STARTUP", "D", "MEDIUM", now));
        assertEquals(2, dao.getLogsBySeverity("HIGH").size());
        assertEquals(1, dao.getLogsBySeverity("LOW").size());
        assertEquals(1, dao.getLogsBySeverity("MEDIUM").size());
    }

    @Test
    void test_deleteLog_removesRecord() {
        EquipmentLog log = new EquipmentLog(0, "PU-001", "STARTUP", "Boot", "LOW", LocalDateTime.now());
        int id = dao.insertLog(log);
        assertTrue(id > 0);
        assertTrue(dao.deleteLog(id));
        assertTrue(dao.getAllLogs().isEmpty());
    }

    @Test
    void test_deleteLog_nonExistentId_returnsFalse() {
        assertFalse(dao.deleteLog(9999));
    }
}
