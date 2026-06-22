package com.example.miems_gui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class OrdersView {

    private final TableView<Map<String, Object>> table = new TableView<>();
    private final Label totalOrdersLabel = new Label("0");
    private final Label totalRevenueLabel = new Label("Rs. 0");
    private final Label latestOrderLabel = UIHelper.subtitle("Latest order: none");
    private final Label selectedFilterLabel = UIHelper.subtitle("Showing all branch orders");
    private final Map<Integer, String> branches = new LinkedHashMap<>();

    public void show(Stage stage) {
        setupColumns();
        loadBranches();

        totalOrdersLabel.getStyleClass().add("metric-number");
        totalRevenueLabel.getStyleClass().add("metric-number");

        VBox ordersCard = UIHelper.card(UIHelper.subtitle("Orders"), totalOrdersLabel, UIHelper.subtitle("Total orders in database"));
        VBox revenueCard = UIHelper.card(UIHelper.subtitle("Revenue"), totalRevenueLabel, UIHelper.subtitle("Total paid amount"));
        VBox latestCard = UIHelper.card(UIHelper.subtitle("Latest Order"), latestOrderLabel, UIHelper.subtitle("Refresh after confirmation to view new order"));
        HBox metrics = new HBox(16, ordersCard, revenueCard, latestCard);
        ordersCard.setPrefWidth(240);
        revenueCard.setPrefWidth(280);
        latestCard.setPrefWidth(430);

        HBox filters = new HBox(10);
        filters.setAlignment(Pos.CENTER_LEFT);
        Button allBtn = UIHelper.secondaryButton("All Orders");
        allBtn.setOnAction(e -> loadOrders(null));
        filters.getChildren().add(allBtn);
        for (Map.Entry<Integer, String> entry : branches.entrySet()) {
            Button b = UIHelper.secondaryButton(shortBranchName(entry.getValue()));
            b.setOnAction(e -> loadOrders(entry.getKey()));
            filters.getChildren().add(b);
        }
        Button refreshBtn = UIHelper.primaryButton("Refresh Orders");
        refreshBtn.setOnAction(e -> loadOrders(null));
        filters.getChildren().add(refreshBtn);

        VBox tableCard = UIHelper.card(UIHelper.title("Orders / Bills"), selectedFilterLabel, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        VBox root = new VBox(16,
                UIHelper.topBarWithBack(stage, "Order Management", "Confirmed orders, payment status and branch order numbers"),
                metrics,
                filters,
                tableCard
        );
        root.setPadding(new Insets(22));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        loadOrders(null);

        Scene scene = new Scene(root, 1240, 720);
        UIHelper.applyStyles(scene);
        stage.setTitle("Melado Orders");
        stage.setScene(scene);
        stage.show();
    }

    private void setupColumns() {
        table.getColumns().clear();
        addColumn("Order ID", "order_id", 90);
        addColumn("Branch", "branch_name", 180);
        addColumn("Branch Order #", "branch_order_no", 130);
        addColumn("Cashier", "cashier_name", 150);
        addColumn("Customer", "customer_name", 160);
        addColumn("Product", "product_name", 220);
        addColumn("Category", "category", 150);
        addColumn("Qty", "quantity", 70);
        addColumn("Subtotal", "subtotal", 110);
        addColumn("Order Total", "total_amount", 120);
        addColumn("Payment", "payment_method", 120);
        addColumn("Status", "status", 100);
        addColumn("Date/Time", "order_datetime", 190);
    }

    private void addColumn(String title, String key, int width) {
        TableColumn<Map<String, Object>, Object> col = new TableColumn<>(title);
        col.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().get(key)));
        col.setPrefWidth(width);
        table.getColumns().add(col);
    }

    private void loadBranches() {
        branches.clear();
        Map<String, Integer> found = new HashMap<>();
        Map<Integer, String> rawNames = new HashMap<>();
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT branch_id, branch_name FROM Branch ORDER BY branch_id");
            while (rs.next()) {
                int id = rs.getInt("branch_id");
                String name = rs.getString("branch_name");
                String lower = name == null ? "" : name.toLowerCase();
                rawNames.put(id, name);
                if (lower.contains("johar") && !found.containsKey("Johar")) found.put("Johar", id);
                else if (lower.contains("dha") && !found.containsKey("DHA")) found.put("DHA", id);
                else if (lower.contains("gulberg") && !found.containsKey("Gulberg")) found.put("Gulberg", id);
            }
        } catch (Exception ex) {
            AlertBox.show("Error loading branches: " + ex.getMessage());
        }
        if (found.containsKey("Johar")) branches.put(found.get("Johar"), rawNames.get(found.get("Johar")));
        if (found.containsKey("DHA")) branches.put(found.get("DHA"), rawNames.get(found.get("DHA")));
        if (found.containsKey("Gulberg")) branches.put(found.get("Gulberg"), rawNames.get(found.get("Gulberg")));
    }

    private String shortBranchName(String name) {
        if (name == null) return "Branch";
        if (name.toLowerCase().contains("johar")) return "Johar";
        if (name.toLowerCase().contains("dha")) return "DHA";
        if (name.toLowerCase().contains("gulberg")) return "Gulberg";
        return name.replace(" Branch", "");
    }

    private void loadOrders(Integer branchId) {
        ObservableList<Map<String, Object>> data = FXCollections.observableArrayList();
        String filter = branchId == null ? "" : " WHERE o.branch_id = ? ";
        String sql = """
                SELECT 
                    o.order_id,
                    b.branch_name,
                    o.branch_order_no,
                    e.name AS cashier_name,
                    ISNULL(c.name, 'Walk-in Customer') AS customer_name,
                    p.name AS product_name,
                    p.category,
                    od.quantity,
                    od.subtotal,
                    o.total_amount,
                    pay.payment_method,
                    pay.status,
                    o.order_datetime
                FROM Orders o
                JOIN Branch b ON o.branch_id = b.branch_id
                JOIN Employee e ON o.employee_id = e.employee_id
                LEFT JOIN Customer c ON o.customer_id = c.customer_id
                JOIN Order_Detail od ON o.order_id = od.order_id
                JOIN Product p ON od.product_id = p.product_id
                JOIN Payment pay ON o.order_id = pay.order_id
                """ + filter + " ORDER BY o.order_id DESC, od.id";

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(sql);
            if (branchId != null) pst.setInt(1, branchId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("order_id", rs.getInt("order_id"));
                row.put("branch_name", rs.getString("branch_name"));
                row.put("branch_order_no", rs.getInt("branch_order_no"));
                row.put("cashier_name", rs.getString("cashier_name"));
                row.put("customer_name", rs.getString("customer_name"));
                row.put("product_name", rs.getString("product_name"));
                row.put("category", rs.getString("category"));
                row.put("quantity", rs.getInt("quantity"));
                row.put("subtotal", rs.getBigDecimal("subtotal"));
                row.put("total_amount", rs.getBigDecimal("total_amount"));
                row.put("payment_method", rs.getString("payment_method"));
                row.put("status", rs.getString("status"));
                row.put("order_datetime", rs.getTimestamp("order_datetime"));
                data.add(row);
            }
            table.setItems(data);
            updateMetrics(con, branchId);
            selectedFilterLabel.setText(branchId == null ? "Showing all branch orders" : "Showing orders for " + branches.get(branchId));
        } catch (Exception ex) {
            AlertBox.show("Error loading orders: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void updateMetrics(Connection con, Integer branchId) throws Exception {
        String filter = branchId == null ? "" : " WHERE branch_id = ? ";
        PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) AS total_orders, ISNULL(SUM(total_amount), 0) AS total_revenue FROM Orders" + filter);
        if (branchId != null) pst.setInt(1, branchId);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            totalOrdersLabel.setText(String.valueOf(rs.getInt("total_orders")));
            totalRevenueLabel.setText("Rs. " + rs.getBigDecimal("total_revenue"));
        }

        PreparedStatement latest = con.prepareStatement("SELECT TOP 1 order_id, branch_order_no, total_amount FROM Orders" + filter + " ORDER BY order_id DESC");
        if (branchId != null) latest.setInt(1, branchId);
        ResultSet lr = latest.executeQuery();
        if (lr.next()) {
            latestOrderLabel.setText("Order ID " + lr.getInt("order_id") + " • Branch #" + lr.getInt("branch_order_no") + " • Rs. " + lr.getBigDecimal("total_amount"));
        } else {
            latestOrderLabel.setText("Latest order: none");
        }
    }
}
