package com.dashboard.controller;

import com.dashboard.dao.EquipmentLogDAO;
import com.dashboard.model.EquipmentLog;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDateTime;

public class AddLogController extends BaseController {

    @FXML private TextField deviceIdField;
    @FXML private TextField eventTypeField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> severityCombo;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private final EquipmentLogDAO dao = new EquipmentLogDAO();
    private EquipmentLog savedLog;

    @Override
    public void initialize(java.net.URL url, java.util.ResourceBundle resourceBundle) {
        severityCombo.getItems().addAll("LOW", "MEDIUM", "HIGH", "CRITICAL");
        severityCombo.getSelectionModel().selectFirst();

        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> closeDialog());
    }

    private void handleSave() {
        String deviceId = deviceIdField.getText().trim();
        String eventType = eventTypeField.getText().trim();
        String description = descriptionArea.getText().trim();
        String severity = severityCombo.getValue();

        if (deviceId.isEmpty() || eventType.isEmpty() || description.isEmpty() || severity == null) {
            showAlert("Validation Error", "All fields are required.");
            return;
        }

        if (!deviceId.matches("[A-Z]{2}-[0-9]{3}")) {
            showAlert("Validation Error", "Device ID must match pattern XX-NNN (e.g. PU-001).");
            return;
        }

        EquipmentLog log = new EquipmentLog(0, deviceId, eventType, description, severity, LocalDateTime.now());
        int id = dao.insertLog(log);
        if (id > 0) {
            log.setId(id);
            savedLog = log;
            closeDialog();
        }
    }

    private void closeDialog() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

    public EquipmentLog getSavedLog() {
        return savedLog;
    }

    public static EquipmentLog showDialog(Stage owner) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    AddLogController.class.getResource("/com/dashboard/add-log-dialog.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initOwner(owner);
            dialog.setTitle("Add Equipment Log");
            dialog.setScene(new Scene(loader.load()));
            dialog.setResizable(false);

            AddLogController controller = loader.getController();
            dialog.showAndWait();
            return controller.getSavedLog();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
