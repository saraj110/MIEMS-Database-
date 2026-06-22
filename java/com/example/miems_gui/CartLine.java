package com.example.miems_gui;

import java.math.BigDecimal;

public class CartLine {
    private final ProductItem product;
    private int quantity;

    public CartLine(ProductItem product) {
        this.product = product;
        this.quantity = 1;
    }

    public ProductItem getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void increase() { quantity++; }
    public void decrease() { if (quantity > 1) quantity--; }
    public BigDecimal getSubtotal() { return product.getPrice().multiply(BigDecimal.valueOf(quantity)); }

    @Override
    public String toString() {
        return product.getName() + "  x" + quantity + "      Rs. " + getSubtotal();
    }
}
