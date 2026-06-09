package com.dashboard.controller;

import com.dashboard.dao.EquipmentLogDAO;
import com.dashboard.model.EquipmentLog;
import com.dashboard.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController extends BaseController {

    @FXML private TextField filterField;
    @FXML private ComboBox<String> severityFilter;
    @FXML private Button addLogButton;
    @FXML private Button deleteSelectedButton;
    @FXML private TableView<EquipmentLog> logTable;
    @FXML private Label statusLabel;
    @FXML private TableColumn<EquipmentLog, Integer> idColumn;
    @FXML private TableColumn<EquipmentLog, String> deviceIdColumn;
    @FXML private TableColumn<EquipmentLog, String> eventTypeColumn;
    @FXML private TableColumn<EquipmentLog, String> descriptionColumn;
    @FXML private TableColumn<EquipmentLog, String> severityColumn;
    @FXML private TableColumn<EquipmentLog, String> timestampColumn;

    private final EquipmentLogDAO dao = new EquipmentLogDAO();
    private ObservableList<EquipmentLog> masterData;
    private FilteredList<EquipmentLog> filteredData;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        SessionManager.getInstance().setSession("eng_user", SessionManager.Role.TECHNICIAN);

        severityFilter.setItems(FXCollections.observableArrayList("ALL", "LOW", "MEDIUM", "HIGH", "CRITICAL"));
        severityFilter.getSelectionModel().selectFirst();

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        deviceIdColumn.setCellValueFactory(new PropertyValueFactory<>("deviceId"));
        eventTypeColumn.setCellValueFactory(new PropertyValueFactory<>("eventType"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        severityColumn.setCellValueFactory(new PropertyValueFactory<>("severity"));
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));

        loadLogs();

        filterField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        severityFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        addLogButton.setOnAction(e -> {
            SessionManager session = SessionManager.getInstance();
            if (!session.isTechnician()) {
                showAlert("Access Denied", "You do not have permission to add logs.");
                return;
            }
            EquipmentLog newLog = AddLogController.showDialog(
                    (javafx.stage.Stage) addLogButton.getScene().getWindow());
            if (newLog != null) {
                masterData.add(newLog);
                updateStatusLabel();
            }
        });

        deleteSelectedButton.setOnAction(e -> {
            SessionManager session = SessionManager.getInstance();
            if (!session.isAdmin()) {
                showAlert("Access Denied", "You do not have permission to delete logs.");
                return;
            }
            EquipmentLog selected = logTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a log entry to delete.");
                return;
            }
            boolean deleted = dao.deleteLog(selected.getId());
            if (deleted) {
                masterData.remove(selected);
                updateStatusLabel();
                showAlert("Deleted", "Log entry deleted successfully.");
            } else {
                showAlert("Error", "Failed to delete log entry.");
            }
        });
    }

    private void loadLogs() {
        List<EquipmentLog> logs = dao.getAllLogs();
        masterData = FXCollections.observableArrayList(logs);
        filteredData = new FilteredList<>(masterData, p -> true);
        logTable.setItems(filteredData);
        updateStatusLabel();
    }

    private void applyFilters() {
        String deviceFilter = filterField.getText();
        String severityFilterValue = severityFilter.getValue();

        filteredData.setPredicate(log -> {
            boolean matchesDevice = true;
            boolean matchesSeverity = true;

            if (deviceFilter != null && !deviceFilter.isEmpty()) {
                String lowerFilter = deviceFilter.toLowerCase();
                matchesDevice = log.getDeviceId() != null
                        && log.getDeviceId().toLowerCase().contains(lowerFilter);
            }

            if (severityFilterValue != null && !severityFilterValue.equals("ALL")) {
                matchesSeverity = log.getSeverity() != null
                        && log.getSeverity().equals(severityFilterValue);
            }

            return matchesDevice && matchesSeverity;
        });

        updateStatusLabel();
    }

    private void updateStatusLabel() {
        SessionManager session = SessionManager.getInstance();
        int total = masterData.size();
        int filtered = filteredData.size();
        statusLabel.setText("User: " + session.getCurrentUser()
                + " | Role: " + session.getCurrentRole()
                + " | Records: " + filtered + " of " + total);
    }
}
