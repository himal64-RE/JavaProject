package com.example.pms.dao;

import com.example.pms.model.Credential;
import com.example.pms.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CredentialDAO {

    public void addCredential(Credential credential, int userId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            // Matches actual DB columns including notes
            String sql = "INSERT INTO credentials(user_id, website_name, account_username, encrypted_password, notes) VALUES (?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, credential.getWebsiteName());
            ps.setString(3, credential.getAccountUsername());
            ps.setString(4, credential.getEncryptedPassword());
            ps.setString(5, credential.getNotes());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Credential> getCredentialsByUser(int userId) {
        List<Credential> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM credentials WHERE user_id = ? ORDER BY created_at DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Credential c = new Credential(
                        rs.getString("website_name"),
                        rs.getString("account_username"),
                        rs.getString("encrypted_password"),
                        rs.getString("notes")
                );
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
