package com.example.orderfoodbtl.Model;

public class InvoiceDetail {
    private String foodName;
    private int quantity;
    private double price;
    private String imagePath;   // ảnh từ file bộ nhớ
    private String imageName;   // ảnh từ drawable

    public InvoiceDetail() {
        // Required for Firebase
    }

    public InvoiceDetail(String foodName, int quantity, double price, String imagePath, String imageName) {
        this.foodName = foodName;
        this.quantity = quantity;
        this.price = price;
        this.imagePath = imagePath;
        this.imageName = imageName;
    }

    // Getters & Setters
    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }
}
