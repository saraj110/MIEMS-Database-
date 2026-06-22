package com.example.miems_gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginView {

    public static int loggedInEmployeeId;
    public static int loggedInBranchId;
    public static int loggedInRoleId;
    public static String loggedInName;
    public static String loggedInUsername;

    public void show(Stage stage) {
        Label badge = new Label("MELADO • PREMIUM DAIRY ICE CREAM");
        badge.getStyleClass().add("login-badge");

        Label welcome = new Label("Welcome Back");
        welcome.getStyleClass().add("login-title");

        Label system = new Label("Sign in to continue to Melado Management System");
        system.getStyleClass().add("login-subtitle");
        system.setWrapText(true);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(320);
        usernameField.getStyleClass().add("login-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(320);
        passwordField.getStyleClass().add("login-field");

        Button loginButton = new Button("Sign In");
        loginButton.getStyleClass().add("login-primary-button");
        loginButton.setPrefWidth(320);

        Label hint = new Label("Demo: owner/1234 • johar_cashier/1234 • dha_cashier/1234 • gulberg_cashier/1234");
        hint.getStyleClass().add("login-hint");
        hint.setWrapText(true);
        hint.setMaxWidth(320);
        hint.setAlignment(Pos.CENTER);

        Label message = new Label();
        message.getStyleClass().add("login-error");
        message.setWrapText(true);
        message.setMaxWidth(320);

        VBox formHeader = new VBox(8, badge, welcome, system);
        formHeader.setAlignment(Pos.CENTER);

        VBox loginCard = new VBox(14, formHeader, usernameField, passwordField, loginButton, hint, message);
        loginCard.getStyleClass().add("login-glass-card");
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setPrefWidth(390);
        loginCard.setMinWidth(390);
        loginCard.setMaxWidth(390);
        loginCard.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane root = new StackPane();
        root.getStyleClass().add("login-root");

        var backgroundImage = UIHelper.image("melado_pink_login.png", 1120, 650);
        backgroundImage.getStyleClass().clear();
        backgroundImage.getStyleClass().add("login-background-image");
        backgroundImage.fitWidthProperty().bind(root.widthProperty());
        backgroundImage.fitHeightProperty().bind(root.heightProperty());
        backgroundImage.setPreserveRatio(false);

        Region overlay = new Region();
        overlay.getStyleClass().add("login-image-overlay");

        root.getChildren().addAll(backgroundImage, overlay, loginCard);
        StackPane.setAlignment(loginCard, Pos.CENTER);
        StackPane.setMargin(loginCard, Insets.EMPTY);

        loginButton.setOnAction(e -> {
            try (Connection con = DBConnection.getConnection()) {
                String sql = """
                        SELECT employee_id, branch_id, role_id, name, username
                        FROM Employee
                        WHERE username = ? AND password = ?
                        """;

                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, usernameField.getText().trim());
                pst.setString(2, passwordField.getText().trim());

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    loggedInEmployeeId = rs.getInt("employee_id");
                    loggedInBranchId = rs.getInt("branch_id");
                    loggedInRoleId = rs.getInt("role_id");
                    loggedInName = rs.getString("name");
                    loggedInUsername = rs.getString("username");

                    // Owner should go directly to the dashboard.
                    if (loggedInRoleId == 1) {
                        new DashboardView().show(stage);
                    }
                    // Cashier login should first select the active cashier for that branch.
                    else if (loggedInRoleId == 3) {
                        new CashierSelectionView(loggedInBranchId).show(stage);
                    }
                    // Managers / inventory users can still go directly to dashboard.
                    else {
                        new DashboardView().show(stage);
                    }
                } else {
                    message.setText("Invalid username or password.");
                }

            } catch (Exception ex) {
                message.setText("Database error. Check SQL Server and credentials.");
                ex.printStackTrace();
            }
        });

        Scene scene = new Scene(root, 1120, 650);
        UIHelper.applyStyles(scene);
        stage.setTitle("Melado Login");
        stage.setScene(scene);
        stage.show();
    }
}
