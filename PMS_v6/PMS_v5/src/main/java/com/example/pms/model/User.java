package com.example.pms.model;

public class User {

    private int userId;
    private String username;
    private String masterPasswordHash;

    public User(String username, String masterPasswordHash) {
        this.username = username;
        this.masterPasswordHash = masterPasswordHash;
    }

    public int getUserId() { return userId; }

    // Added setUserId so UserDAO.loginUser can set it from the database
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }

    public String getMasterPasswordHash() { return masterPasswordHash; }
}
