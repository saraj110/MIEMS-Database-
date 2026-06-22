package com.example.miems_gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CashierSelectionView {
    private final int branchId;
    private final ObservableList<CashierOption> cashiers = FXCollections.observableArrayList();
    private final ListView<CashierOption> cashierList = new ListView<>();

    public CashierSelectionView(int branchId) {
        this.branchId = branchId;
    }

    public void show(Stage stage) {
        loadCashiers();

        cashierList.setItems(cashiers);
        cashierList.setPrefHeight(260);
        cashierList.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        if (!cashiers.isEmpty()) cashierList.getSelectionModel().select(0);

        Label title = UIHelper.title("Select Cashier");
        Label subtitle = UIHelper.subtitle("Choose the active cashier for this branch before opening the dashboard.");

        Button continueBtn = UIHelper.primaryButton("Continue to Dashboard");
        continueBtn.setMaxWidth(Double.MAX_VALUE);
        continueBtn.setOnAction(e -> openDashboard(stage));

        Button backBtn = UIHelper.secondaryButton("← Back to Login");
        backBtn.setMaxWidth(Double.MAX_VALUE);
        backBtn.setOnAction(e -> new LoginView().show(stage));

        VBox selectorCard = UIHelper.card(
                title,
                subtitle,
                UIHelper.subtitle("Branch ID: " + branchId),
                cashierList,
                continueBtn,
                backBtn
        );
        selectorCard.setAlignment(Pos.CENTER_LEFT);
        selectorCard.setMaxWidth(520);

        VBox imageCard = UIHelper.card(
                UIHelper.image("melado_cover.png", 390, 300),
                UIHelper.title("Melado POS"),
                UIHelper.subtitle("Billing will be saved under the cashier you select here.")
        );
        imageCard.setAlignment(Pos.CENTER);
        imageCard.setMaxWidth(430);

        HBox root = new HBox(32, imageCard, selectorCard);
        root.setPadding(new Insets(38));
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 980, 610);
        UIHelper.applyStyles(scene);
        stage.setTitle("Select Cashier");
        stage.setScene(scene);
        stage.show();
    }

    private void loadCashiers() {
        cashiers.clear();
        String sql = """
                SELECT employee_id, name, branch_id
                FROM Employee
                WHERE branch_id = ? AND role_id = 3
                ORDER BY employee_id
                """;
        try (Connection con = DBConnection.getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, branchId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                cashiers.add(new CashierOption(
                        rs.getInt("employee_id"),
                        rs.getString("name"),
                        rs.getInt("branch_id")
                ));
            }
        } catch (Exception ex) {
            AlertBox.show("Error loading branch cashiers: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void openDashboard(Stage stage) {
        CashierOption selected = cashierList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertBox.show("Please select a cashier first.");
            return;
        }

        LoginView.loggedInEmployeeId = selected.employeeId();
        LoginView.loggedInBranchId = selected.branchId();
        LoginView.loggedInRoleId = 3;
        LoginView.loggedInName = selected.name();

        new DashboardView().show(stage);
    }

    private record CashierOption(int employeeId, String name, int branchId) {
        @Override
        public String toString() {
            return name + "  •  Employee ID " + employeeId;
        }
    }
}
