/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import model.Friend;
import model.User;
import model.Notification;
import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FriendController {
    
    private Connection connection;
    private UserController userController;
    private NotificationController notificationController;
    
    public FriendController() {
        this.connection = DatabaseConnection.getConnection();
        this.userController = new UserController();
        this.notificationController = new NotificationController();
    }
    
    // ==================== Friend Request Operations ====================
    
    /**
     * Send friend request - مع إضافة إشعار
     */
    public boolean sendFriendRequest(int userId, int friendId) {
        // Check if not already friends or request pending
        if (areFriends(userId, friendId) || hasPendingRequest(userId, friendId)) {
            System.out.println("❌ Already friends or request pending");
            return false;
        }
        
        String query = "INSERT INTO friends (user_id, friend_id, status) VALUES (?, ?, 'pending')";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, friendId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // ✅ إرسال إشعار للمستخدم المستقبل
                User sender = userController.getUserById(userId);
                
                if (sender != null) {
                    Notification notification = new Notification();
                    notification.setUserId(friendId);
                    notification.setType("friend_request");
                    notification.setContent(sender.getName() + " sent you a friend request");
                    notification.setReferenceId(userId); // reference_id هو userId بتاع المرسل
                    
                    notificationController.createNotification(notification);
                }
                
                System.out.println("✅ Friend request sent");
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error sending friend request: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Accept friend request - مع إضافة إشعار
     */
    public boolean acceptFriendRequest(int userId, int friendId) {
        String query = "UPDATE friends SET status = 'accepted' " +
                       "WHERE user_id = ? AND friend_id = ? AND status = 'pending'";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, friendId); // The one who sent the request
            pstmt.setInt(2, userId);   // The one accepting
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // ✅ إرسال إشعار للمستخدم اللي أرسل الطلب
                User accepter = userController.getUserById(userId);
                
                if (accepter != null) {
                    Notification notification = new Notification();
                    notification.setUserId(friendId);
                    notification.setType("friend_accept");
                    notification.setContent(accepter.getName() + " accepted your friend request");
                    notification.setReferenceId(userId);
                    
                    notificationController.createNotification(notification);
                }
                
                System.out.println("✅ Friend request accepted");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error accepting friend request: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Reject friend request
     */
    public boolean rejectFriendRequest(int userId, int friendId) {
        String query = "UPDATE friends SET status = 'rejected' " +
                       "WHERE user_id = ? AND friend_id = ? AND status = 'pending'";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, friendId); // The one who sent the request
            pstmt.setInt(2, userId);   // The one rejecting
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Friend request rejected");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error rejecting friend request: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Remove friend
     */
    public boolean removeFriend(int userId, int friendId) {
        String query = "DELETE FROM friends WHERE " +
                       "(user_id = ? AND friend_id = ?) OR " +
                       "(user_id = ? AND friend_id = ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, friendId);
            pstmt.setInt(3, friendId);
            pstmt.setInt(4, userId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Friend removed");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error removing friend: " + e.getMessage());
        }
        return false;
    }
    
    // ==================== Get Friends Lists ====================
    
    /**
     * Get all friends of a user
     */
    public List<User> getFriendsList(int userId) {
        List<User> friends = new ArrayList<>();
        String query = "SELECT u.* FROM users u " +
                       "JOIN friends f ON " +
                       "(f.user_id = ? AND f.friend_id = u.id) OR " +
                       "(f.friend_id = ? AND f.user_id = u.id) " +
                       "WHERE f.status = 'accepted' " +
                       "ORDER BY u.name";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                User friend = extractFriendFromResultSet(rs);
                friends.add(friend);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting friends list: " + e.getMessage());
        }
        
        return friends;
    }
    
    /**
     * Get pending friend requests (received)
     */
    public List<User> getPendingRequests(int userId) {
        List<User> requests = new ArrayList<>();
        String query = "SELECT u.* FROM users u " +
                       "JOIN friends f ON f.user_id = u.id " +
                       "WHERE f.friend_id = ? AND f.status = 'pending' " +
                       "ORDER BY f.created_at DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                User requester = extractFriendFromResultSet(rs);
                requests.add(requester);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting pending requests: " + e.getMessage());
        }
        
        return requests;
    }
    
    /**
     * Get sent friend requests (waiting for acceptance)
     */
    public List<User> getSentRequests(int userId) {
        List<User> sentRequests = new ArrayList<>();
        String query = "SELECT u.* FROM users u " +
                       "JOIN friends f ON f.friend_id = u.id " +
                       "WHERE f.user_id = ? AND f.status = 'pending' " +
                       "ORDER BY f.created_at DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                User friend = extractFriendFromResultSet(rs);
                sentRequests.add(friend);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting sent requests: " + e.getMessage());
        }
        
        return sentRequests;
    }
    
    /**
     * Get friend suggestions (users who are not friends)
     */
    public List<User> getFriendSuggestions(int userId, int limit) {
        List<User> suggestions = new ArrayList<>();
        String query = "SELECT u.* FROM users u " +
                       "WHERE u.id != ? " +
                       "AND u.id NOT IN (" +
                       "    SELECT CASE " +
                       "        WHEN f.user_id = ? THEN f.friend_id " +
                       "        WHEN f.friend_id = ? THEN f.user_id " +
                       "    END " +
                       "    FROM friends f " +
                       "    WHERE (f.user_id = ? OR f.friend_id = ?) " +
                       "    AND f.status IN ('accepted', 'pending')" +
                       ") " +
                       "ORDER BY RAND() " +
                       "LIMIT ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, userId);
            pstmt.setInt(4, userId);
            pstmt.setInt(5, userId);
            pstmt.setInt(6, limit);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                User user = extractFriendFromResultSet(rs);
                suggestions.add(user);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting suggestions: " + e.getMessage());
        }
        
        return suggestions;
    }
    
    // ==================== Check Status ====================
    
    /**
     * Check if two users are friends
     */
    public boolean areFriends(int userId1, int userId2) {
        String query = "SELECT id FROM friends WHERE " +
                       "((user_id = ? AND friend_id = ?) OR " +
                       "(user_id = ? AND friend_id = ?)) " +
                       "AND status = 'accepted'";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId1);
            pstmt.setInt(2, userId2);
            pstmt.setInt(3, userId2);
            pstmt.setInt(4, userId1);
            
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            System.out.println("❌ Error checking friendship: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if there's a pending request between users
     */
    public boolean hasPendingRequest(int userId1, int userId2) {
        String query = "SELECT id FROM friends WHERE " +
                       "((user_id = ? AND friend_id = ?) OR " +
                       "(user_id = ? AND friend_id = ?)) " +
                       "AND status = 'pending'";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId1);
            pstmt.setInt(2, userId2);
            pstmt.setInt(3, userId2);
            pstmt.setInt(4, userId1);
            
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            System.out.println("❌ Error checking pending request: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get friend status between two users
     */
    public String getFriendStatus(int userId1, int userId2) {
        if (userId1 == userId2) return "self";
        
        String query = "SELECT status FROM friends WHERE " +
                       "(user_id = ? AND friend_id = ?) OR " +
                       "(user_id = ? AND friend_id = ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId1);
            pstmt.setInt(2, userId2);
            pstmt.setInt(3, userId2);
            pstmt.setInt(4, userId1);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String status = rs.getString("status");
                // Check if the request was sent by userId1
                if (status.equals("pending")) {
                    // Check who sent the request
                    String checkSender = "SELECT user_id FROM friends WHERE " +
                                       "user_id = ? AND friend_id = ? AND status = 'pending'";
                    PreparedStatement pstmt2 = connection.prepareStatement(checkSender);
                    pstmt2.setInt(1, userId1);
                    pstmt2.setInt(2, userId2);
                    ResultSet rs2 = pstmt2.executeQuery();
                    
                    if (rs2.next()) {
                        return "request_sent"; // userId1 sent the request
                    } else {
                        return "request_received"; // userId1 received the request
                    }
                }
                return status;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting friend status: " + e.getMessage());
        }
        
        return "not_friends";
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Helper method to extract User from ResultSet
     */
    private User extractFriendFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setProfilePicture(rs.getString("profile_picture"));
        user.setBio(rs.getString("bio"));
        return user;
    }
    
    /**
     * Get friend count
     */
    public int getFriendCount(int userId) {
        String query = "SELECT COUNT(*) as count FROM friends WHERE " +
                       "(user_id = ? OR friend_id = ?) AND status = 'accepted'";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting friend count: " + e.getMessage());
        }
        
        return 0;
    }
}