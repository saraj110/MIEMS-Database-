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

public class InventoryView {

    private final TableView<Map<String, Object>> stockTable = new TableView<>();
    private final TableView<Map<String, Object>> valueTable = new TableView<>();
    private final Label selectedBranchLabel = UIHelper.subtitle("Select a branch to view stock and inventory.");
    private final Map<Integer, String> branches = new LinkedHashMap<>();
    private final Map<Button, Integer> branchButtonIds = new LinkedHashMap<>();

    public void show(Stage stage) {
        setupStockColumns();
        setupValueColumns();
        loadBranches();

        HBox branchButtons = new HBox(12);
        branchButtons.setAlignment(Pos.CENTER_LEFT);
        Label select = UIHelper.subtitle("Select Branch");
        branchButtons.getChildren().add(select);

        for (Map.Entry<Integer, String> entry : branches.entrySet()) {
            Button branchBtn = UIHelper.secondaryButton(shortBranchName(entry.getValue()));
            branchBtn.getStyleClass().add("branch-button");
            branchBtn.setOnAction(e -> {
                highlightSelectedBranch(branchBtn);
                loadBranchInventory(entry.getKey(), entry.getValue());
            });
            branchButtonIds.put(branchBtn, entry.getKey());
            branchButtons.getChildren().add(branchBtn);
        }

        VBox stockCard = UIHelper.card(UIHelper.title("Stock"), stockTable);
        VBox valueCard = UIHelper.card(UIHelper.title("Inventory Value"), valueTable);
        stockCard.setPrefWidth(650);
        valueCard.setPrefWidth(430);
        HBox tables = new HBox(16, stockCard, valueCard);
        HBox.setHgrow(stockCard, Priority.ALWAYS);
        HBox.setHgrow(valueCard, Priority.ALWAYS);

        VBox note = UIHelper.card(UIHelper.subtitle("Only the three Melado branches are shown here: Johar, DHA and Gulberg. Click a branch button to see that branch's stock and inventory values."));

        VBox root = new VBox(16,
                UIHelper.topBarWithBack(stage, "Branch Stock & Inventory", "View each branch separately"),
                branchButtons,
                selectedBranchLabel,
                tables,
                note
        );
        root.setPadding(new Insets(22));
        VBox.setVgrow(tables, Priority.ALWAYS);

        Scene scene = new Scene(root, 1180, 700);
        UIHelper.applyStyles(scene);
        stage.setTitle("Melado Inventory");
        stage.setScene(scene);
        stage.show();

        if (!branchButtonIds.isEmpty()) {
            Button firstButton = branchButtonIds.keySet().iterator().next();
            highlightSelectedBranch(firstButton);
            int firstBranchId = branchButtonIds.get(firstButton);
            loadBranchInventory(firstBranchId, branches.get(firstBranchId));
        }
    }

    private void setupStockColumns() {
        stockTable.getColumns().clear();
        addColumn(stockTable, "Branch", "branch_name", 170);
        addColumn(stockTable, "Raw Material", "raw_material", 190);
        addColumn(stockTable, "Unit", "unit", 80);
        addColumn(stockTable, "Current Stock", "stock_quantity", 130);
        addColumn(stockTable, "Reorder Level", "reorder_level", 130);
        addColumn(stockTable, "Status", "status", 120);
    }

    private void setupValueColumns() {
        valueTable.getColumns().clear();
        addColumn(valueTable, "Item", "raw_material", 180);
        addColumn(valueTable, "Stock", "stock_quantity", 90);
        addColumn(valueTable, "Value (Rs.)", "inventory_value", 130);
        addColumn(valueTable, "Status", "status", 100);
    }

    private void addColumn(TableView<Map<String, Object>> table, String title, String key, int width) {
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
        String lower = name.toLowerCase();
        if (lower.contains("johar")) return "Johar";
        if (lower.contains("dha")) return "DHA";
        if (lower.contains("gulberg")) return "Gulberg";
        return name.replace(" Branch", "");
    }

    private void highlightSelectedBranch(Button selectedButton) {
        for (Button button : branchButtonIds.keySet()) {
            button.getStyleClass().remove("branch-button-active");
        }
        selectedButton.getStyleClass().add("branch-button-active");
    }

    private void loadBranchInventory(int branchId, String branchName) {
        selectedBranchLabel.setText("Viewing stock and inventory for: " + shortBranchName(branchName));
        String where = " WHERE i.branch_id = ? ";
        loadData(where, branchId);
    }

    private void loadData(String whereClause, int branchId) {
        ObservableList<Map<String, Object>> stockData = FXCollections.observableArrayList();
        ObservableList<Map<String, Object>> valueData = FXCollections.observableArrayList();

        String sql = """
                SELECT 
                    b.branch_name,
                    rm.name AS raw_material,
                    rm.unit,
                    i.stock_quantity,
                    i.reorder_level,
                    rm.cost_per_unit,
                    (i.stock_quantity * rm.cost_per_unit) AS inventory_value,
                    CASE 
                        WHEN i.stock_quantity <= 0 THEN 'Out of Stock'
                        WHEN i.stock_quantity <= i.reorder_level THEN 'Low Stock'
                        ELSE 'In Stock'
                    END AS status
                FROM Inventory i
                JOIN Branch b ON i.branch_id = b.branch_id
                JOIN Raw_Material rm ON i.material_id = rm.material_id
                """ + whereClause + " ORDER BY b.branch_name, rm.name";

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, branchId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("branch_name", rs.getString("branch_name"));
                row.put("raw_material", rs.getString("raw_material"));
                row.put("unit", rs.getString("unit"));
                row.put("stock_quantity", rs.getBigDecimal("stock_quantity"));
                row.put("reorder_level", rs.getBigDecimal("reorder_level"));
                row.put("inventory_value", rs.getBigDecimal("inventory_value"));
                row.put("status", rs.getString("status"));
                stockData.add(row);
                valueData.add(row);
            }
            stockTable.setItems(stockData);
            valueTable.setItems(valueData);
        } catch (Exception ex) {
            AlertBox.show("Error loading inventory: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
