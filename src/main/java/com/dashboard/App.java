package com.dashboard;

import com.dashboard.dao.EquipmentLogDAO;
import com.dashboard.model.EquipmentLog;
import com.dashboard.util.DBUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.LocalDateTime;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        DBUtil.initializeDB();
        seedSampleData();

        Parent root = FXMLLoader.load(getClass().getResource("/com/dashboard/main-view.fxml"));
        primaryStage.setTitle("Engineering Dashboard");
        primaryStage.setScene(new Scene(root, 900, 600));
        primaryStage.show();
    }

    private void seedSampleData() {
        EquipmentLogDAO dao = new EquipmentLogDAO();
        if (!dao.getAllLogs().isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        dao.insertLog(new EquipmentLog(0, "PUMP-001", "STARTUP", "Pump started successfully", "LOW", now.minusHours(5)));
        dao.insertLog(new EquipmentLog(0, "MOTOR-042", "OVERHEAT", "Motor temperature exceeding threshold", "HIGH", now.minusHours(3)));
        dao.insertLog(new EquipmentLog(0, "SENSOR-007", "CALIBRATION", "Sensor calibration completed", "MEDIUM", now.minusHours(2)));
        dao.insertLog(new EquipmentLog(0, "VALVE-103", "FAILURE", "Pressure valve failure detected", "CRITICAL", now.minusHours(1)));
        dao.insertLog(new EquipmentLog(0, "PUMP-001", "SHUTDOWN", "Pump normal shutdown", "LOW", now.minusMinutes(30)));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
