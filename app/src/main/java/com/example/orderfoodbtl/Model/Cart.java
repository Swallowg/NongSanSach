package com.example.orderfoodbtl.Model;

import android.content.Context;

import com.example.orderfoodbtl.R;
import com.google.firebase.auth.FirebaseAuth;

public class Cart {
    private String productId;
    private String name;
    private String category;
    private int price;
    private String imageName;
    private double rating;
    private int quantity;
    private String userId;
    private String imagePath;

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Cart() {
        // Bắt buộc có constructor rỗng cho Firebase
    }

    // Constructor từ Product
    public Cart(Product product) {
        this.productId = product.getId();
        this.name = product.getName();
        this.category = product.getCategory();
        this.price = (int) product.getPrice();
        this.imageName = product.getImageName();
        this.imagePath = product.getImagePath();
        this.rating = product.getRating();
        this.quantity = 1; // mặc định 1 khi thêm vào giỏ
        this.userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }
    public Cart(Product product, int quantity) {
        this.productId = product.getId();
        this.name = product.getName();
        this.category = product.getCategory();
        this.price = (int) product.getPrice();
        this.imageName = product.getImageName();
        this.imagePath = product.getImagePath();
        this.rating = product.getRating();
        this.quantity = quantity;
        this.userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    // Getters & Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
    public double getTotalPrice() {
        return price * quantity;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUserId() {
        return userId;
    }
    // Get resource ID for image based on image name
    public int getImageResId(Context context) {
        // Lookup image resource based on image name
        int resID = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        return resID;
    }
}
