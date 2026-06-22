package com.example.miems_gui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class ReportsView {

    private final TableView<Map<String, Object>> table = new TableView<>();
    private final Label reportTitle = UIHelper.title("Branch Sales Report");
    private final Label reportSubtitle = UIHelper.subtitle("Revenue and order count by branch");
    private final VBox chartBox = UIHelper.card();

    public void show(Stage stage) {
        Button branchSalesBtn = UIHelper.secondaryButton("Branch Sales");
        Button topProductsBtn = UIHelper.secondaryButton("Top Products");
        Button employeeBtn = UIHelper.secondaryButton("Employee Performance");
        Button stockBtn = UIHelper.secondaryButton("Stock Movement");

        branchSalesBtn.setOnAction(e -> loadBranchSales());
        topProductsBtn.setOnAction(e -> loadTopProducts());
        employeeBtn.setOnAction(e -> loadEmployeePerformance());
        stockBtn.setOnAction(e -> loadStockMovement());

        HBox buttons = new HBox(10, branchSalesBtn, topProductsBtn, employeeBtn, stockBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox tableCard = UIHelper.card(reportTitle, reportSubtitle, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        chartBox.setPrefWidth(360);

        HBox content = new HBox(16, tableCard, chartBox);
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        VBox root = new VBox(16, UIHelper.topBarWithBack(stage, "Reports", "Sales, products, employees and stock movement"), buttons, content);
        root.setPadding(new Insets(22));
        VBox.setVgrow(content, Priority.ALWAYS);

        loadBranchSales();

        Scene scene = new Scene(root, 1180, 700);
        UIHelper.applyStyles(scene);
        stage.setTitle("Melado Reports");
        stage.setScene(scene);
        stage.show();
    }

    private void addColumn(String title, String key, int width) {
        TableColumn<Map<String, Object>, Object> col = new TableColumn<>(title);
        col.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().get(key)));
        col.setPrefWidth(width);
        table.getColumns().add(col);
    }

    private void resetColumns(String[] keys, String[] titles, int[] widths) {
        table.getColumns().clear();
        for (int i = 0; i < keys.length; i++) addColumn(titles[i], keys[i], widths[i]);
    }

    private void loadBranchSales() {
        reportTitle.setText("Branch Sales Report");
        reportSubtitle.setText("Total orders and revenue by branch");
        String[] keys = {"branch_name", "total_orders", "total_revenue"};
        resetColumns(keys, new String[]{"Branch", "Total Orders", "Total Revenue (Rs.)"}, new int[]{260, 180, 220});
        String sql = """
                SELECT b.branch_name, COUNT(o.order_id) AS total_orders, ISNULL(SUM(o.total_amount), 0) AS total_revenue
                FROM Branch b
                LEFT JOIN Orders o ON o.branch_id = b.branch_id
                GROUP BY b.branch_name
                ORDER BY b.branch_name
                """;
        ObservableList<Map<String, Object>> data = loadData(sql, keys);
        makeChart("Branch Revenue", data, "branch_name", "total_revenue");
    }

    private void loadTopProducts() {
        reportTitle.setText("Top Products Report");
        reportSubtitle.setText("Best-selling menu items from order details");
        String[] keys = {"product_name", "category", "total_quantity_sold", "total_sales"};
        resetColumns(keys, new String[]{"Product", "Category", "Qty Sold", "Total Sales (Rs.)"}, new int[]{280, 190, 140, 190});
        String sql = """
                SELECT p.name AS product_name, p.category, ISNULL(SUM(od.quantity), 0) AS total_quantity_sold, ISNULL(SUM(od.subtotal), 0) AS total_sales
                FROM Product p
                LEFT JOIN Order_Detail od ON od.product_id = p.product_id
                GROUP BY p.name, p.category
                ORDER BY total_quantity_sold DESC, p.name
                """;
        ObservableList<Map<String, Object>> data = loadData(sql, keys);
        makeChart("Top Quantity Sold", data, "product_name", "total_quantity_sold");
    }

    private void loadEmployeePerformance() {
        reportTitle.setText("Employee Performance Report");
        reportSubtitle.setText("Orders handled and sales amount by cashiers only");
        String[] keys = {"employee_name", "branch_name", "total_orders_handled", "total_sales"};
        resetColumns(keys, new String[]{"Employee", "Branch", "Orders Handled", "Total Sales (Rs.)"}, new int[]{230, 230, 180, 200});
        String sql = """
                SELECT e.name AS employee_name, b.branch_name, COUNT(o.order_id) AS total_orders_handled, ISNULL(SUM(o.total_amount), 0) AS total_sales
                FROM Employee e
                JOIN Branch b ON e.branch_id = b.branch_id
                LEFT JOIN Orders o ON o.employee_id = e.employee_id
                WHERE e.role_id = 3
                GROUP BY e.name, b.branch_name
                ORDER BY total_sales DESC
                """;
        ObservableList<Map<String, Object>> data = loadData(sql, keys);
        makeChart("Employee Sales", data, "employee_name", "total_sales");
    }

    private void loadStockMovement() {
        reportTitle.setText("Stock Movement Report");
        reportSubtitle.setText("Inventory changes by branch and material");
        String[] keys = {"movement_id", "branch_name", "raw_material", "quantity_change", "movement_type", "movement_datetime"};
        resetColumns(keys, new String[]{"ID", "Branch", "Raw Material", "Qty Change", "Type", "Date/Time"}, new int[]{80, 190, 220, 130, 140, 220});
        String sql = """
                SELECT sm.movement_id, b.branch_name, ISNULL(rm.name, 'Item #' + CAST(sm.item_id AS VARCHAR)) AS raw_material,
                       sm.quantity_change, sm.movement_type, sm.movement_datetime
                FROM Stock_Movement sm
                JOIN Branch b ON sm.branch_id = b.branch_id
                LEFT JOIN Raw_Material rm ON sm.item_id = rm.material_id
                ORDER BY sm.movement_datetime DESC
                """;
        ObservableList<Map<String, Object>> data = loadData(sql, keys);
        makeChart("Stock Changes", data, "branch_name", "quantity_change");
    }

    private ObservableList<Map<String, Object>> loadData(String sql, String[] keys) {
        ObservableList<Map<String, Object>> data = FXCollections.observableArrayList();
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (String key : keys) row.put(key, rs.getObject(key));
                data.add(row);
            }
            table.setItems(data);
        } catch (Exception ex) {
            AlertBox.show("Error loading report: " + ex.getMessage());
            ex.printStackTrace();
        }
        return data;
    }

    private void makeChart(String title, ObservableList<Map<String, Object>> data, String labelKey, String numberKey) {
        chartBox.getChildren().clear();
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        int limit = Math.min(8, data.size());
        for (int i = 0; i < limit; i++) {
            Map<String, Object> row = data.get(i);
            Object label = row.get(labelKey);
            Object value = row.get(numberKey);
            Number n = value instanceof Number ? (Number) value : 0;
            String labelText = label == null ? "N/A" : label.toString();
            if (labelText.length() > 15) labelText = labelText.substring(0, 15) + "…";
            series.getData().add(new XYChart.Data<>(labelText, n));
        }
        chart.getData().add(series);
        chart.setPrefHeight(430);
        chartBox.getChildren().addAll(UIHelper.title("Visual Summary"), chart);
    }
}
