package com.example.miems_gui;

import javafx.scene.control.Alert;

public class AlertBox {
    public static void show(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("MIEMS");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}