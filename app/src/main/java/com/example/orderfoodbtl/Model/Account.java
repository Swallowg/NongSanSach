package com.example.orderfoodbtl.Model;

public class Account {
    private String id;
    private String name;
    private String email;

    public Account() {
        // Constructor mặc định cho Firebase
    }

    public Account(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Getter và Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
