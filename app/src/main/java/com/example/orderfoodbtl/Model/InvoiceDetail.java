package com.example.orderfoodbtl.Model;

public class InvoiceDetail {
    private String foodName;
    private int quantity;
    private double price;

    public InvoiceDetail() {
        // Required for Firebase
    }
    public InvoiceDetail(String foodName, int quantity, double price) {
        this.foodName = foodName;
        this.quantity = quantity;
        this.price = price;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }
}
