package com.example.orderfoodbtl.Model;

public class Invoice {
    private String id;
    private String userName;
    private String date;
    private String status;
    private String userId;
    private double total_amount;

    // Constructor mặc định cần thiết cho Firebase
    public Invoice() {}

    public Invoice(String id,String userId, String userName, String date, String status, double total_amount) {
        this.id = id;
        this.userName = userName;
        this.date = date;
        this.status = status;
        this.total_amount = total_amount;
        this.userId = userId;
    }

    public Invoice(String date, String id, String status, double total_amount, String userId, String userName) {
        this.date = date;
        this.id = id;
        this.status = status;
        this.total_amount = total_amount;
        this.userId = userId;
        this.userName = userName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotal_amount() {
        return total_amount;
    }

    public void setTotal_amount(double total_amount) {
        this.total_amount = total_amount;
    }
}
