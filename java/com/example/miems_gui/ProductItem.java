package com.example.miems_gui;

import java.math.BigDecimal;

public class ProductItem {
    private final int id;
    private final String name;
    private final String category;
    private final BigDecimal price;

    public ProductItem(int id, String name, String category, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
}
