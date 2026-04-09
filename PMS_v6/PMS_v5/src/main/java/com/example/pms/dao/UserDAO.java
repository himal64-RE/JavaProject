package com.example.pms.dao;

import com.example.pms.model.User;
import com.example.pms.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public boolean registerUser(User user) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "INSERT INTO users(username, master_password_hash) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getMasterPasswordHash());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public User loginUser(String username, String hashedPassword) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return null;
        try {
            String sql = "SELECT * FROM users WHERE username = ? AND master_password_hash = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, hashedPassword);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User(rs.getString("username"), rs.getString("master_password_hash"));
                user.setUserId(rs.getInt("user_id"));
                return user;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Checks if a username is already taken — used during registration validation
    public boolean usernameExists(String username) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "SELECT user_id FROM users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
