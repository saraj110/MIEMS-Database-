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
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;

public class ProductView {
    private final ObservableList<ProductItem> allProducts = FXCollections.observableArrayList();
    private final TextField searchField = new TextField();
    private final TilePane productGrid = new TilePane();
    private final Map<String, Button> filterButtons = new LinkedHashMap<>();
    private String activeFilter = "All";

    public void show(Stage stage) {
        loadProducts();

        searchField.setPromptText("Search ice creams, shakes, popsicles, toppings...");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, oldValue, newValue) -> rebuildGrid());

        productGrid.setHgap(16);
        productGrid.setVgap(16);
        productGrid.setPrefColumns(4);
        productGrid.setPadding(new Insets(16));

        HBox header = UIHelper.topBarWithBack(stage, "Menu", "Click Cups, Cones, Shakes, Popsicles or Toppings to view only that section");
        HBox filters = buildFilters();
        rebuildGrid();

        ScrollPane scroll = new ScrollPane(productGrid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox root = new VBox(14, header, searchField, filters, scroll);
        root.setPadding(new Insets(22));

        Scene scene = new Scene(root, 1120, 720);
        UIHelper.applyStyles(scene);
        stage.setTitle("Melado Menu");
        stage.setScene(scene);
        stage.show();
    }

    private HBox buildFilters() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        for (String label : List.of("All", "Cones", "Cups", "Shakes", "Popsicles", "Toppings")) {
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
        allProducts.clear();
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT product_id, name, category, price FROM Product ORDER BY category, name";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                allProducts.add(new ProductItem(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getBigDecimal("price")
                ));
            }
        } catch (Exception ex) {
            AlertBox.show("Error loading products: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void rebuildGrid() {
        productGrid.getChildren().clear();
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        Collection<ProductItem> unique = allProducts.stream()
                .filter(p -> p.getName().toLowerCase().contains(keyword) || p.getCategory().toLowerCase().contains(keyword))
                .filter(p -> activeFilter.equals("All") || UIHelper.displayCategory(p.getCategory()).equals(activeFilter))
                .collect(Collectors.toMap(
                        p -> UIHelper.slug(p.getName()) + "|" + UIHelper.displayCategory(p.getCategory()),
                        p -> p,
                        (a, b) -> a,
                        LinkedHashMap::new
                ))
                .values();

        for (ProductItem product : unique) {
            productGrid.getChildren().add(card(product));
        }
    }

    private VBox card(ProductItem product) {
        var img = UIHelper.productImage(UIHelper.imageForProduct(product.getName(), product.getCategory()), 180, 120);
        Label name = new Label(product.getName());
        name.getStyleClass().add("product-name");
        name.setWrapText(true);
        Label category = UIHelper.subtitle(UIHelper.displayCategory(product.getCategory()));
        Label price = new Label("Rs. " + product.getPrice());
        price.getStyleClass().add("price");
        Button details = UIHelper.secondaryButton("View");
        details.setOnAction(e -> showDetails(product));

        VBox box = new VBox(8, img, name, category, price, details);
        box.setPadding(new Insets(12));
        box.setAlignment(Pos.TOP_LEFT);
        box.setPrefSize(205, 260);
        box.getStyleClass().add("product-card");
        return box;
    }

    private void showDetails(ProductItem product) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(product.getName());
        VBox box = new VBox(12,
                UIHelper.productImage(UIHelper.imageForProduct(product.getName(), product.getCategory()), 360, 220),
                UIHelper.title(product.getName()),
                UIHelper.subtitle("Category: " + UIHelper.displayCategory(product.getCategory())),
                new Label("Price: Rs. " + product.getPrice()),
                UIHelper.subtitle("Each item now shows its correct flavour image without repetition.")
        );
        box.setPadding(new Insets(18));
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }
}
