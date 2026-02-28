/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;


import model.Notification;
import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationController {
    
    private Connection connection;
    
    public NotificationController() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    /**
     * Create notification
     */
    public boolean createNotification(Notification notification) {
        String query = "INSERT INTO notifications (user_id, type, content, reference_id) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, notification.getUserId());
            pstmt.setString(2, notification.getType());
            pstmt.setString(3, notification.getContent());
            pstmt.setInt(4, notification.getReferenceId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    notification.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error creating notification: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get user notifications
     */
    public List<Notification> getUserNotifications(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 50";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Notification notification = new Notification();
                notification.setId(rs.getInt("id"));
                notification.setUserId(rs.getInt("user_id"));
                notification.setType(rs.getString("type"));
                notification.setContent(rs.getString("content"));
                notification.setReferenceId(rs.getInt("reference_id"));
                notification.setRead(rs.getBoolean("is_read"));
                notification.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                notifications.add(notification);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting notifications: " + e.getMessage());
        }
        
        return notifications;
    }
    
    /**
     * Get unread count
     */
    public int getUnreadCount(int userId) {
        String query = "SELECT COUNT(*) as count FROM notifications WHERE user_id = ? AND is_read = false";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting unread count: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Mark notification as read
     */
    public boolean markAsRead(int notificationId) {
        String query = "UPDATE notifications SET is_read = true WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, notificationId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error marking notification as read: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Mark all as read
     */
    public boolean markAllAsRead(int userId) {
        String query = "UPDATE notifications SET is_read = true WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.out.println("❌ Error marking all as read: " + e.getMessage());
            return false;
        }
    }
}