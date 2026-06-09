# Engineering Dashboard

## Overview

A JavaFX desktop application for monitoring equipment logs with role-based access control, SQLite persistence, and an MVC architecture. The dashboard provides a table view of equipment events with filtering by device ID and severity, an add-log modal dialog, and delete functionality gated by user roles.

## Architecture

```
App.java                              [Entry point, DB init, seed data]
   |
   v
DashboardController (BaseController)  [UI logic, filtering, user session]
   |                |
   v                v
EquipmentLogDAO    SessionManager     [Data access]  [Role gates: VIEWER, TECHNICIAN, ADMIN]
   |
   v
DBUtil                               [SQLite connection factory]
   |
   v
engineering.db (SQLite)              [equipment_logs table]
```

- **Model**: `EquipmentLog` (id, deviceId, eventType, description, severity, timestamp)
- **View**: FXML layouts (`main-view.fxml`, `add-log-dialog.fxml`)
- **Controller**: `DashboardController`, `AddLogController` (both extend `BaseController`)
- **DAO**: `EquipmentLogDAO` (accepts injected Connection for testability)
- **Auth**: `SessionManager` singleton controls permission gates (VIEWER / TECHNICIAN / ADMIN)

## Build and Run

```bash
mvn compile
mvn javafx:run
```

## Running Tests

```bash
mvn test
```

## Default Credentials

The application simulates a login by setting the session on startup in `DashboardController.initialize()`:

| Field | Value |
|-------|-------|
| User   | `eng_user` |
| Role   | `TECHNICIAN` |

To demo the ADMIN role (unlocks delete), change the role in `DashboardController.java`:

```java
SessionManager.getInstance().setSession("admin_user", SessionManager.Role.ADMIN);
```

## Design Decisions

- **MVC architecture**: Separates data (Model), presentation (FXML View), and logic (Controller). The DAO layer isolates persistence, and controllers reference it without SQL knowledge.
- **Singleton SessionManager**: A single point of truth for the current user's role simplifies permission checks across the application without thread-local or framework-specific injection.
- **Try-with-resources for all DB calls**: Ensures PreparedStatement and ResultSet objects are always closed, preventing resource leaks. When a Connection is injected (e.g. in tests with an in-memory database), the DAO skips closing it so the test manages the connection lifecycle.
