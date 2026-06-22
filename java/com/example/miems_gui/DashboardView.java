package com.example.miems_gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DashboardView {
    private Label productValue;
    private Label orderValue;
    private Label customerValue;
    private Label lowStockValue;

    public void show(Stage stage) {
        boolean isCashier = LoginView.loggedInRoleId == 3;
        boolean isOwner = LoginView.loggedInRoleId == 1;

        String roleText = isOwner ? "Owner" : (isCashier ? "Cashier" : "Staff");
        HBox header = UIHelper.topBar(
                "Melado Dashboard",
                "Welcome, " + LoginView.loggedInName + " • " + roleText + " • Branch ID " + LoginView.loggedInBranchId
        );

        Button productsBtn = UIHelper.secondaryButton("🍨 Menu");
        Button salesBtn = UIHelper.secondaryButton("🛒 Billing");
        Button inventoryBtn = UIHelper.secondaryButton("📦 Inventory");
        Button reportsBtn = UIHelper.secondaryButton("📊 Reports");
        Button ordersBtn = UIHelper.secondaryButton("🧾 Orders");
        Button refreshBtn = UIHelper.secondaryButton("↻ Refresh");
        Button logoutBtn = UIHelper.primaryButton("Logout");

        for (Button b : new Button[]{productsBtn, salesBtn, inventoryBtn, reportsBtn, ordersBtn, refreshBtn}) {
            b.getStyleClass().add("nav-button");
        }

        productsBtn.setOnAction(e -> new ProductView().show(new Stage()));
        salesBtn.setOnAction(e -> {
            if (LoginView.loggedInRoleId == 3) {
                new SalesView().show(new Stage());
            } else {
                AlertBox.show("Billing / order taking is allowed only for cashiers. Owner can view reports, inventory and order history.");
            }
        });
        inventoryBtn.setOnAction(e -> new InventoryView().show(new Stage()));
        reportsBtn.setOnAction(e -> new ReportsView().show(new Stage()));
        ordersBtn.setOnAction(e -> new OrdersView().show(new Stage()));
        refreshBtn.setOnAction(e -> refreshStats());
        logoutBtn.setOnAction(e -> new LoginView().show(stage));

        HBox nav = new HBox(12);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.getChildren().add(productsBtn);
        if (isCashier) {
            nav.getChildren().add(salesBtn);
        }
        nav.getChildren().addAll(inventoryBtn, reportsBtn, ordersBtn, refreshBtn, logoutBtn);

        VBox heroText = new VBox(10);
        Label heroTitle = new Label(isCashier ? "Ready to take a new order" : "Owner Control Center");
        heroTitle.getStyleClass().add("hero-title");

        if (isCashier) {
            Button startOrder = UIHelper.primaryButton("Start New Order");
            startOrder.setOnAction(e -> new SalesView().show(new Stage()));
            heroText.getChildren().addAll(
                    heroTitle,
                    UIHelper.subtitle("Billing and order-taking are available for selected cashiers only."),
                    startOrder
            );
        } else {
            heroText.getChildren().addAll(
                    heroTitle,
                    UIHelper.subtitle("Owner can monitor reports, inventory, order history and menu. Billing is reserved for cashiers."),
                    UIHelper.subtitle("Use Reports, Inventory and Orders from the top navigation.")
            );
        }

        HBox hero = new HBox(26, heroText, UIHelper.image("melado_cover.png", 430, 230));
        hero.setPadding(new Insets(22));
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.getStyleClass().add("card");
        HBox.setHgrow(heroText, Priority.ALWAYS);

        GridPane stats = new GridPane();
        stats.setHgap(18);
        stats.setVgap(18);
        VBox products = statCard("Products", "0", "Active menu items");
        VBox orders = statCard("Orders", "0", "Total orders");
        VBox customers = statCard("Customers", "0", "Registered customers");
        VBox lowStock = statCard("Low Stock", "0", "Items needing reorder");
        stats.add(products, 0, 0);
        stats.add(orders, 1, 0);
        stats.add(customers, 2, 0);
        stats.add(lowStock, 3, 0);

        VBox summary = UIHelper.card(
                UIHelper.title(isCashier ? "Cashier permissions" : "Owner permissions"),
                UIHelper.subtitle(isCashier ? "Cashiers can open Billing and place orders." : "Owner cannot place billing orders from the GUI."),
                UIHelper.subtitle("Owner can view Reports, Inventory and Order History."),
                UIHelper.subtitle("Order count refreshes from database after each confirmed cashier order.")
        );

        VBox root = new VBox(18, header, nav, hero, stats, summary);
        root.setPadding(new Insets(24));

        Scene scene = new Scene(root, 1180, 740);
        UIHelper.applyStyles(scene);
        stage.focusedProperty().addListener((obs, was, isNow) -> { if (isNow) refreshStats(); });
        refreshStats();
        stage.setTitle("Melado Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    private VBox statCard(String title, String value, String subtitle) {
        Label number = new Label(value);
        number.getStyleClass().add("metric-number");
        if (title.equals("Products")) productValue = number;
        if (title.equals("Orders")) orderValue = number;
        if (title.equals("Customers")) customerValue = number;
        if (title.equals("Low Stock")) lowStockValue = number;
        VBox card = UIHelper.card(UIHelper.subtitle(title), number, UIHelper.subtitle(subtitle));
        card.setPrefWidth(250);
        return card;
    }

    private void refreshStats() {
        if (productValue != null) productValue.setText(count("Product"));
        if (orderValue != null) orderValue.setText(count("Orders"));
        if (customerValue != null) customerValue.setText(count("Customer"));
        if (lowStockValue != null) lowStockValue.setText(lowStockCount());
    }

    private String count(String table) {
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table);
            rs.next();
            return String.valueOf(rs.getInt(1));
        } catch (Exception e) {
            return "0";
        }
    }

    private String lowStockCount() {
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Inventory WHERE stock_quantity <= reorder_level");
            rs.next();
            return String.valueOf(rs.getInt(1));
        } catch (Exception e) {
            return "0";
        }
    }
}
