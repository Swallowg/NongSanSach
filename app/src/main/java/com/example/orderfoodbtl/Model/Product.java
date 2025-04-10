package com.example.orderfoodbtl.Model;

import android.content.Context;

import java.io.Serializable;

public class Product implements Serializable {
    private String id;
    private String category;
    private String imageName;
    private String name;
    private double rating;
    private double price;
    private int quantity;
    private String description;
    private String sellerId; //  Thêm thuộc tính sellerId (ID người bán)
    private String imagePath;

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }



    public Product() {
    }

    public Product(String id, String category, String imageName, String name, String description,
                   double rating, double price, int quantity, String sellerId) {
        this.id = id;
        this.category = category;
        this.imageName = imageName;
        this.name = name;
        this.rating = rating;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
        this.sellerId = sellerId;
    }

    public Product(String category, String imageName, String name, String description,
                   double rating, double price, int quantity, String sellerId) {
        this.category = category;
        this.imageName = imageName;
        this.name = name;
        this.rating = rating;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
        this.sellerId = sellerId;
    }

    // 🔽 Getter/Setter cho sellerId
    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    // Getters and Setters
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity; // Return product quantity
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity; // Update product quantity
    }

    // Getter and Setter for Description
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Method to calculate total price of the product (price * quantity)
    public double getTotalPrice() {
        return price * quantity;
    }

    // Override toString for easy logging and debugging
    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", category='" + category + '\'' +
                ", imageName='" + imageName + '\'' +
                ", name='" + name + '\'' +
                ", rating=" + rating +
                ", price=" + price +
                ", quantity=" + quantity +
                ", description='" + description + '\'' +
                '}';
    }

    // Getter and Setter for ID
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // Get resource ID for image based on image name
    public int getImageResId(Context context) {
        // Lookup image resource based on image name
        int resID = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        return resID;
    }
}
