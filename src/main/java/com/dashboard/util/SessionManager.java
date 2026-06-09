package com.dashboard.util;

public class SessionManager {

    public enum Role {
        VIEWER, TECHNICIAN, ADMIN
    }

    private static final SessionManager INSTANCE = new SessionManager();

    private String currentUser;
    private Role currentRole = Role.VIEWER;

    SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void setSession(String user, Role role) {
        this.currentUser = user;
        this.currentRole = role;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public Role getCurrentRole() {
        return currentRole;
    }

    public boolean isAdmin() {
        return currentRole == Role.ADMIN;
    }

    public boolean isTechnician() {
        return currentRole == Role.TECHNICIAN || currentRole == Role.ADMIN;
    }
}
