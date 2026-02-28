/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;




import model.PrivacySettings;
import database.DatabaseConnection;
import java.sql.*;

public class PrivacyController {
    
    private Connection connection;
    
    public PrivacyController() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    /**
     * Get privacy settings for a user
     */
    public PrivacySettings getUserPrivacySettings(int userId) {
        String query = "SELECT * FROM privacy_settings WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractPrivacyFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting privacy settings: " + e.getMessage());
        }
        
        // Return default settings if not found
        return createDefaultPrivacySettings(userId);
    }
    
    /**
     * Create default privacy settings for a user
     */
    private PrivacySettings createDefaultPrivacySettings(int userId) {
        String query = "INSERT INTO privacy_settings " +
                       "(user_id, default_post_privacy, who_can_send_requests, " +
                       "profile_visibility, who_can_comment, friends_list_visibility, " +
                       "tagging_permission) VALUES (?, 'public', 'everyone', 'public', 'everyone', 'friends', 'everyone')";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                PrivacySettings settings = new PrivacySettings();
                settings.setId(rs.getInt(1));
                settings.setUserId(userId);
                settings.setDefaultPostPrivacy("public");
                settings.setWhoCanSendRequests("everyone");
                settings.setProfileVisibility("public");
                settings.setWhoCanComment("everyone");
                settings.setFriendsListVisibility("friends");
                settings.setTaggingPermission("everyone");
                return settings;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error creating default privacy: " + e.getMessage());
        }
        
        return new PrivacySettings();
    }
    
    /**
     * Update privacy settings
     */
    public boolean updatePrivacySettings(PrivacySettings settings) {
        String query = "UPDATE privacy_settings SET " +
                       "default_post_privacy = ?, " +
                       "who_can_send_requests = ?, " +
                       "profile_visibility = ?, " +
                       "who_can_comment = ?, " +
                       "friends_list_visibility = ?, " +
                       "tagging_permission = ? " +
                       "WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, settings.getDefaultPostPrivacy());
            pstmt.setString(2, settings.getWhoCanSendRequests());
            pstmt.setString(3, settings.getProfileVisibility());
            pstmt.setString(4, settings.getWhoCanComment());
            pstmt.setString(5, settings.getFriendsListVisibility());
            pstmt.setString(6, settings.getTaggingPermission());
            pstmt.setInt(7, settings.getUserId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error updating privacy settings: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get default post privacy for user
     */
    public String getDefaultPostPrivacy(int userId) {
        String query = "SELECT default_post_privacy FROM privacy_settings WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("default_post_privacy");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting default privacy: " + e.getMessage());
        }
        
        return "public"; // Default
    }
    
    /**
     * Extract privacy settings from ResultSet
     */
    private PrivacySettings extractPrivacyFromResultSet(ResultSet rs) throws SQLException {
        PrivacySettings settings = new PrivacySettings();
        settings.setId(rs.getInt("id"));
        settings.setUserId(rs.getInt("user_id"));
        settings.setDefaultPostPrivacy(rs.getString("default_post_privacy"));
        settings.setWhoCanSendRequests(rs.getString("who_can_send_requests"));
        settings.setProfileVisibility(rs.getString("profile_visibility"));
        settings.setWhoCanComment(rs.getString("who_can_comment"));
        settings.setFriendsListVisibility(rs.getString("friends_list_visibility"));
        settings.setTaggingPermission(rs.getString("tagging_permission"));
        
        if (rs.getTimestamp("created_at") != null) {
            settings.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            settings.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        
        return settings;
    }
}