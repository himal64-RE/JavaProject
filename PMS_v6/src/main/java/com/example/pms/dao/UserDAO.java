package com.example.pms.dao;

import com.example.pms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * UserDAO — extends BaseDAO (INHERITANCE) and implements IUserDAO (POLYMORPHISM).
 * Handles all database operations related to the User model.
 */
public class UserDAO extends BaseDAO implements IUserDAO {

    @Override
    public boolean registerUser(User user) {
        if (!isConnected()) return false;
        Connection conn = getConnection();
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

    @Override
    public User loginUser(String username, String hashedPassword) {
        if (!isConnected()) return null;
        Connection conn = getConnection();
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

    @Override
    public boolean usernameExists(String username) {
        if (!isConnected()) return false;
        Connection conn = getConnection();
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
