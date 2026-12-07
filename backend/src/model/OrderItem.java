package model;

import java.util.PrimitiveIterator;

public class OrderItem {
    private int productId;
    private String productName;
    private int quantity;
    private double unitPrice;

    public OrderItem(int productId, String productName, int quantity, double unitPrice) {

        if (productId <= 0
                || isBlankName(productName)
                || containsLineBreak(productName)
                || quantity <= 0
                || unitPrice < 0
                || unitPrice != unitPrice
                || unitPrice > Double.MAX_VALUE) {
            throw new IllegalArgumentException("Ürün bilgileri geçersiz.");

        }

        this.quantity = quantity;
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
    }

    private boolean isBlankName(String name) {
        if (name == null) {
            return true;
        }

        int index = 0;
        while (index < name.length()) {
            char character = name.charAt(index);

            if (character != ' '
                    && character != '\t'
                    && character != '\n'
                    && character != '\r') {
                return false;
            }

            index++;
        }

        return true;
    }

    private boolean containsLineBreak(String name) {
        if (name == null) {
            return false;
        }

        int index = 0;

        while (index < name.length()) {
            char character = name.charAt(index);

            if (character == '\n' || character == '\r') {
                return true;
            }

            index++;
        }
        return false;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Miktar sıfırdan büyük olmalı.");
        }

        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "OrderItem{" + "productId=" + productId + ", productName='" + productName + '\'' + ", quantity=" + quantity + ", unitPrice=" + unitPrice + '}';
    }
}
