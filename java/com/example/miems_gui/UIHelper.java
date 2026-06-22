package com.example.miems_gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public class UIHelper {
    public static void applyStyles(Scene scene) {
        var css = UIHelper.class.getResource("/com/example/miems_gui/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
    }

    public static Label title(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("screen-title");
        return label;
    }

    public static Label subtitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("subtitle");
        return label;
    }

    public static Button primaryButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("primary-button");
        return button;
    }

    public static Button secondaryButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        return button;
    }

    public static Button backButton(Stage stage) {
        Button button = secondaryButton("← Back");
        button.getStyleClass().add("back-button");
        button.setOnAction(e -> stage.close());
        return button;
    }

    public static VBox card(Node... children) {
        VBox box = new VBox(10, children);
        box.setPadding(new Insets(18));
        box.getStyleClass().add("card");
        return box;
    }

    public static HBox horizontalCard(Node... children) {
        HBox box = new HBox(14, children);
        box.setPadding(new Insets(16));
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("card");
        return box;
    }

    public static ImageView image(String name, double width, double height) {
        InputStream stream = UIHelper.class.getResourceAsStream("/com/example/miems_gui/images/" + name);
        ImageView imageView = new ImageView();
        if (stream != null) {
            imageView.setImage(new Image(stream));
        }
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        imageView.getStyleClass().add("rounded-image");
        return imageView;
    }

    public static StackPane productImage(String name, double width, double height) {
        InputStream stream = UIHelper.class.getResourceAsStream("/com/example/miems_gui/images/" + name);
        ImageView imageView = new ImageView();
        if (stream != null) {
            imageView.setImage(new Image(stream));
        }
        imageView.setFitWidth(width - 10);
        imageView.setFitHeight(height - 10);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.getStyleClass().add("rounded-image");

        StackPane pane = new StackPane(imageView);
        pane.setAlignment(Pos.CENTER);
        pane.setPrefSize(width, height);
        pane.setMinSize(width, height);
        pane.setMaxSize(width, height);
        pane.setStyle("-fx-background-color: #fff9fb; -fx-background-radius: 16; -fx-border-color: #ffe2eb; -fx-border-radius: 16;");
        return pane;
    }

    public static String imageForProduct(String productName, String category) {
        String p = slug(productName);
        Map<String, String> images = new LinkedHashMap<>();
        images.put("strawberry_cone", "strawberry_cone.jpg");
        images.put("bubble_gum_cone", "bubble_gum_cone.jpg");
        images.put("royal_falooda_cone", "royal_falooda_cone.jpg");
        images.put("karak_chai_cone", "karak_chai_cone.jpg");
        images.put("kulfa_delight_cone", "kulfa_delight_cone.jpg");
        images.put("vanilla_creamy_cone", "vanilla_creamy_cone.jpg");
        images.put("rose_pistachio_cone", "rose_pistachio_cone.jpg");
        images.put("oreo_cookies_n_cream_cone", "oreo_cookies_n_cream_cone.jpg");
        images.put("blueberry_cone", "blueberry_cone.jpg");
        images.put("tangy_lemon_cone", "tangy_lemon_cone.jpg");
        images.put("belgian_chocolate_cone", "belgian_chocolate_cone.jpg");
        images.put("mango_mania_cone", "mango_mania_cone.jpg");
        images.put("vanilla_cookie_cone", "vanilla_cookie_cone.jpg");

        images.put("strawberry_cup", "strawberry_cup.jpg");
        images.put("bubble_gum_cup", "bubble_gum_cup.jpg");
        images.put("royal_falooda_cup", "royal_falooda_cup.jpg");
        images.put("karak_chai_cup", "karak_chai_cup.jpg");
        images.put("kulfa_delight_cup", "kulfa_delight_cup.jpg");
        images.put("vanilla_creamy_cup", "vanilla_creamy_cup.jpg");
        images.put("rose_pistachio_cup", "rose_pistachio_cup.jpg");
        images.put("oreo_cookies_n_cream_cup", "oreo_cookies_n_cream_cup.jpg");
        images.put("blueberry_cup", "blueberry_cup.jpg");
        images.put("tangy_lemon_cup", "tangy_lemon_cup.jpg");
        images.put("belgian_chocolate_cup", "belgian_chocolate_cup.jpg");
        images.put("mango_mania_cup", "mango_mania_cup.jpg");
        images.put("vanilla_cookie_cup", "vanilla_cookie_cup.jpg");

        images.put("bubble_gum_shake", "bubble_gum_shake.jpg");
        images.put("tangy_lemon_shake", "tangy_lemon_shake.jpg");
        images.put("naughty_blueberry_shake", "naughty_blueberry_shake.jpg");
        images.put("oreo_cocktail_shake", "oreo_cocktail_shake.jpg");
        images.put("belgian_chocolate_shake", "belgian_chocolate_shake.jpg");
        images.put("vanilla_cookies_shake", "vanilla_cookies_shake.jpg");
        images.put("mango_mania_shake", "mango_mania_shake.jpg");
        images.put("royal_falooda_shake", "royal_falooda_shake.jpg");
        images.put("strawberry_shake", "strawberry_shake.jpg");
        images.put("vanilla_creamy_shake", "vanilla_creamy_shake.jpg");
        images.put("kulfa_delight_shake", "kulfa_delight_shake.jpg");
        images.put("rose_pistachio_shake", "rose_pistachio_shake.jpg");

        images.put("strawberry_popsicle", "strawberry_popsicle.jpg");
        images.put("lychee_popsicle", "lychee_popsicle.jpg");
        images.put("lychi_popsicle", "lychee_popsicle.jpg");
        images.put("falsa_popsicle", "falsa_popsicle.jpg");
        images.put("mango_popsicle", "mango_popsicle.jpg");
        images.put("jamun_popsicle", "jamun_popsicle.jpg");
        images.put("mint_margarita_popsicle", "mint_margarita_popsicle.jpg");
        images.put("lemon_popsicle", "lemon_popsicle.jpg");
        images.put("pomegranate_popsicle", "pomegranate_popsicle.jpg");
        images.put("chocolate_popsicle", "chocolate_popsicle.jpg");

        images.put("sprinkles_topping", "sprinkles_topping.jpg");
        images.put("m_m_topping", "m_m_topping.jpg");
        images.put("lotus_biscuit_topping", "lotus_biscuit_topping.jpg");
        images.put("chocolate_roll_topping", "chocolate_roll_topping.jpg");
        images.put("chocolate_cookie_topping", "chocolate_cookie_topping.jpg");
        images.put("chocolate_syrup_topping", "chocolate_syrup_topping.jpg");
        images.put("pistachio_syrup_topping", "pistachio_syrup_topping.jpg");
        images.put("marshmallow_topping", "marshmallow_topping.jpg");
        images.put("caramel_syrup_topping", "caramel_syrup_topping.jpg");
        images.put("banana_topping", "banana_topping.jpg");
        images.put("kala_khatta_syrup_topping", "kala_khatta_syrup_topping.jpg");
        images.put("oreo_cookies_topping", "oreo_cookies_topping.jpg");
        images.put("strawberry_syrup_topping", "strawberry_syrup_topping.jpg");
        images.put("cherry_syrup_topping", "cherry_syrup_topping.jpg");
        images.put("mango_syrup_topping", "mango_syrup_topping.jpg");

        return images.getOrDefault(p, imageForCategory(category));
    }

    public static String imageForCategory(String category) {
        String c = category == null ? "" : category.toLowerCase();
        if (c.contains("cone")) return "strawberry_cone.jpg";
        if (c.contains("cup")) return "strawberry_cup.jpg";
        if (c.contains("shake")) return "strawberry_shake.jpg";
        if (c.contains("popsicle")) return "strawberry_popsicle.jpg";
        if (c.contains("topping")) return "sprinkles_topping.jpg";
        return "strawberry_cup.jpg";
    }

    public static String slug(String value) {
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    public static String displayCategory(String category) {
        String c = category == null ? "" : category.toLowerCase();
        if (c.contains("cone")) return "Cones";
        if (c.contains("cup")) return "Cups";
        if (c.contains("shake")) return "Shakes";
        if (c.contains("popsicle")) return "Popsicles";
        if (c.contains("topping")) return "Toppings";
        return category;
    }

    public static HBox topBar(String title, String subtitle) {
        Label titleLabel = title(title);
        Label sub = subtitle(subtitle);
        VBox text = new VBox(2, titleLabel, sub);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(12, text, spacer);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(8, 4, 12, 4));
        return bar;
    }

    public static HBox topBarWithBack(Stage stage, String title, String subtitle) {
        Button back = backButton(stage);
        Label titleLabel = title(title);
        Label sub = subtitle(subtitle);
        VBox text = new VBox(2, titleLabel, sub);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(14, back, text, spacer);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(8, 4, 12, 4));
        return bar;
    }

    public static Label statusBadge(String text) {
        Label badge = new Label(text);
        badge.getStyleClass().add("status-badge");
        String lower = text == null ? "" : text.toLowerCase();
        if (lower.contains("low")) badge.getStyleClass().add("status-low");
        else if (lower.contains("out") || lower.contains("critical")) badge.getStyleClass().add("status-out");
        else badge.getStyleClass().add("status-ok");
        return badge;
    }
}
