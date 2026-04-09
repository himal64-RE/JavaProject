package com.example.pms.dao;

import com.example.pms.model.Credential;
import com.example.pms.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CredentialDAO {

    public boolean addCredential(Credential credential, int userId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "INSERT INTO credentials(user_id, website_name, account_username, encrypted_password, notes) VALUES (?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, credential.getWebsiteName());
            ps.setString(3, credential.getAccountUsername());
            ps.setString(4, credential.getEncryptedPassword());
            ps.setString(5, credential.getNotes());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE: allows editing an existing credential row by its ID
    public boolean updateCredential(Credential credential) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "UPDATE credentials SET website_name=?, account_username=?, encrypted_password=?, notes=? WHERE credential_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, credential.getWebsiteName());
            ps.setString(2, credential.getAccountUsername());
            ps.setString(3, credential.getEncryptedPassword());
            ps.setString(4, credential.getNotes());
            ps.setInt(5, credential.getCredentialId());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE: removes a credential by its ID
    public boolean deleteCredential(int credentialId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "DELETE FROM credentials WHERE credential_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, credentialId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Credential> getCredentialsByUser(int userId) {
        List<Credential> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return list;
        try {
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
                c.setCredentialId(rs.getInt("credential_id"));
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Checks if a credential for the same website+account already exists for this user
    public boolean credentialExists(int userId, String websiteName, String accountUsername) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "SELECT credential_id FROM credentials WHERE user_id=? AND website_name=? AND account_username=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, websiteName);
            ps.setString(3, accountUsername);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
