package com.example.miems_gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class SalesView {
    private final ObservableList<ProductItem> products = FXCollections.observableArrayList();
    private final Map<Integer, CartLine> cart = new LinkedHashMap<>();
    private final ListView<CartLine> cartList = new ListView<>();
    private final Label subtotalLabel = new Label("Subtotal: Rs. 0");
    private final Label taxLabel = new Label("Tax 5%: Rs. 0");
    private final Label totalLabel = new Label("Total: Rs. 0");
    private final ComboBox<String> paymentBox = new ComboBox<>();
    private final TextField searchField = new TextField();
    private final TilePane productGrid = new TilePane();
    private final Map<String, Button> filterButtons = new LinkedHashMap<>();
    private String activeFilter = "All";

    public void show(Stage stage) {
        if (LoginView.loggedInRoleId != 3) {
            AlertBox.show("Billing / order taking is allowed only for cashiers. Please login as a branch cashier and select the active cashier.");
            return;
        }
        loadProducts();

        searchField.setPromptText("Search menu items...");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, oldValue, newValue) -> rebuildGrid());

        paymentBox.getItems().addAll("Cash", "Card", "JazzCash", "Easypaisa");
        paymentBox.setValue("Cash");

        productGrid.setHgap(14);
        productGrid.setVgap(14);
        productGrid.setPrefColumns(3);
        productGrid.setPadding(new Insets(12));
        rebuildGrid();

        ScrollPane menuScroll = new ScrollPane(productGrid);
        menuScroll.setFitToWidth(true);
        menuScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        Button clearBtn = UIHelper.secondaryButton("Clear Cart");
        clearBtn.setOnAction(e -> { cart.clear(); refreshCart(); });

        Button confirmButton = UIHelper.primaryButton("Place Order");
        confirmButton.setMaxWidth(Double.MAX_VALUE);
        confirmButton.setOnAction(e -> confirmOrder());

        VBox cartBox = UIHelper.card(
                UIHelper.title("My Cart"), cartList, subtotalLabel, taxLabel, totalLabel,
                UIHelper.subtitle("Payment Method"), paymentBox, clearBtn, confirmButton
        );
        cartBox.setPrefWidth(340);
        VBox.setVgrow(cartList, Priority.ALWAYS);

        HBox filters = buildFilters();
        VBox left = new VBox(12, UIHelper.topBarWithBack(stage, "Billing / POS", "Select a category button to show only those items"), searchField, filters, menuScroll);
        HBox root = new HBox(18, left, cartBox);
        root.setPadding(new Insets(22));
        HBox.setHgrow(left, Priority.ALWAYS);

        Scene scene = new Scene(root, 1160, 720);
        UIHelper.applyStyles(scene);
        stage.setTitle("Melado Billing");
        stage.setScene(scene);
        stage.show();
    }

    private HBox buildFilters() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        for (String label : java.util.List.of("All", "Cones", "Cups", "Shakes", "Popsicles", "Toppings")) {
            Button button = UIHelper.secondaryButton(label);
            button.setOnAction(e -> {
                activeFilter = label;
                updateActiveFilterStyles();
                rebuildGrid();
            });
            filterButtons.put(label, button);
            box.getChildren().add(button);
        }
        updateActiveFilterStyles();
        return box;
    }

    private void updateActiveFilterStyles() {
        for (Map.Entry<String, Button> entry : filterButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("branch-button-active");
            if (entry.getKey().equals(activeFilter)) {
                entry.getValue().getStyleClass().add("branch-button-active");
            }
        }
    }

    private void loadProducts() {
        products.clear();
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT product_id, name, category, price FROM Product ORDER BY category, name";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                products.add(new ProductItem(rs.getInt("product_id"), rs.getString("name"), rs.getString("category"), rs.getBigDecimal("price")));
            }
        } catch (Exception ex) {
            AlertBox.show("Error loading products: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void rebuildGrid() {
        productGrid.getChildren().clear();
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        var unique = products.stream()
                .filter(product -> product.getName().toLowerCase().contains(keyword) || product.getCategory().toLowerCase().contains(keyword))
                .filter(product -> activeFilter.equals("All") || UIHelper.displayCategory(product.getCategory()).equals(activeFilter))
                .collect(Collectors.toMap(
                        p -> UIHelper.slug(p.getName()) + "|" + UIHelper.displayCategory(p.getCategory()),
                        p -> p,
                        (a, b) -> a,
                        LinkedHashMap::new
                ))
                .values();

        for (ProductItem product : unique) {
            productGrid.getChildren().add(productCard(product));
        }
    }

    private VBox productCard(ProductItem product) {
        Label name = new Label(product.getName());
        name.getStyleClass().add("product-name");
        name.setWrapText(true);
        Label category = UIHelper.subtitle(UIHelper.displayCategory(product.getCategory()));
        Label price = new Label("Rs. " + product.getPrice());
        price.getStyleClass().add("price");
        Button add = UIHelper.primaryButton("Add +");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setOnAction(e -> addToCart(product));
        VBox card = new VBox(8, UIHelper.productImage(UIHelper.imageForProduct(product.getName(), product.getCategory()), 160, 105), name, category, price, add);
        card.setPadding(new Insets(10));
        card.setPrefSize(190, 245);
        card.setAlignment(Pos.TOP_LEFT);
        card.getStyleClass().add("product-card");
        return card;
    }

    private void addToCart(ProductItem product) {
        CartLine line = cart.get(product.getId());
        if (line == null) cart.put(product.getId(), new CartLine(product));
        else line.increase();
        refreshCart();
    }

    private void refreshCart() {
        cartList.setItems(FXCollections.observableArrayList(cart.values()));
        BigDecimal subtotal = cart.values().stream().map(CartLine::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.05"));
        BigDecimal total = subtotal.add(tax);
        subtotalLabel.setText("Subtotal: Rs. " + subtotal);
        taxLabel.setText("Tax 5%: Rs. " + tax);
        totalLabel.setText("Total: Rs. " + total);
    }

    private BigDecimal getGrandTotal() {
        BigDecimal subtotal = cart.values().stream().map(CartLine::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return subtotal.add(subtotal.multiply(new BigDecimal("0.05")));
    }

    private void confirmOrder() {
        if (cart.isEmpty()) {
            AlertBox.show("Cart is empty.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            int branchId = LoginView.loggedInBranchId;
            int employeeId = LoginView.loggedInEmployeeId;
            int branchOrderNo = getNextBranchOrderNo(con, branchId);
            BigDecimal grandTotal = getGrandTotal();

            String orderSql = """
                    INSERT INTO Orders
                    (branch_id, employee_id, customer_id, order_datetime, total_amount, branch_order_no)
                    OUTPUT INSERTED.order_id
                    VALUES (?, ?, NULL, GETDATE(), ?, ?)
                    """;
            PreparedStatement orderStmt = con.prepareStatement(orderSql);
            orderStmt.setInt(1, branchId);
            orderStmt.setInt(2, employeeId);
            orderStmt.setBigDecimal(3, grandTotal);
            orderStmt.setInt(4, branchOrderNo);

            ResultSet orderRs = orderStmt.executeQuery();
            orderRs.next();
            int orderId = orderRs.getInt(1);

            String detailSql = "INSERT INTO Order_Detail (order_id, product_id, quantity, subtotal) VALUES (?, ?, ?, ?)";
            PreparedStatement detailStmt = con.prepareStatement(detailSql);
            for (CartLine line : cart.values()) {
                detailStmt.setInt(1, orderId);
                detailStmt.setInt(2, line.getProduct().getId());
                detailStmt.setInt(3, line.getQuantity());
                detailStmt.setBigDecimal(4, line.getSubtotal());
                detailStmt.addBatch();
            }
            detailStmt.executeBatch();

            String paymentSql = "INSERT INTO Payment (order_id, payment_method, amount_paid, status) VALUES (?, ?, ?, 'Paid')";
            PreparedStatement paymentStmt = con.prepareStatement(paymentSql);
            paymentStmt.setInt(1, orderId);
            paymentStmt.setString(2, paymentBox.getValue());
            paymentStmt.setBigDecimal(3, grandTotal);
            paymentStmt.executeUpdate();

            con.commit();
            showConfirmation(orderId, branchOrderNo, grandTotal);
            cart.clear();
            refreshCart();
        } catch (Exception ex) {
            AlertBox.show("Error confirming order: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private int getNextBranchOrderNo(Connection con, int branchId) throws SQLException {
        PreparedStatement pst = con.prepareStatement("SELECT ISNULL(MAX(branch_order_no), 0) + 1 FROM Orders WHERE branch_id = ?");
        pst.setInt(1, branchId);
        ResultSet rs = pst.executeQuery();
        rs.next();
        return rs.getInt(1);
    }

    private void showConfirmation(int orderId, int branchOrderNo, BigDecimal grandTotal) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Order Confirmed");
        VBox content = new VBox(14,
                UIHelper.title("Yay! Order Confirmed"),
                UIHelper.subtitle("Order ID: " + orderId + " • Branch Order No: " + branchOrderNo),
                UIHelper.image("melado_cover.png", 320, 190),
                new Label("Total Paid: Rs. " + grandTotal),
                UIHelper.subtitle("Payment: " + paymentBox.getValue())
        );
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }
}
