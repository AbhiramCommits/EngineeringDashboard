package com.dashboard.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionManagerTest {

    @Test
    void test_defaultRole_isViewer() {
        SessionManager session = new SessionManager();
        assertEquals(SessionManager.Role.VIEWER, session.getCurrentRole());
    }

    @Test
    void test_isTechnician_trueForTechnicianRole() {
        SessionManager session = new SessionManager();
        session.setSession("user", SessionManager.Role.TECHNICIAN);
        assertTrue(session.isTechnician());
    }

    @Test
    void test_isTechnician_trueForAdminRole() {
        SessionManager session = new SessionManager();
        session.setSession("admin", SessionManager.Role.ADMIN);
        assertTrue(session.isTechnician());
    }

    @Test
    void test_isAdmin_falseForTechnician() {
        SessionManager session = new SessionManager();
        session.setSession("tech", SessionManager.Role.TECHNICIAN);
        assertFalse(session.isAdmin());
    }
}
