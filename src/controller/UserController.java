/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;


import model.User;
import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class UserController {
    
    private Connection connection;
    
    public UserController() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Hash password using SHA-256 with salt
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // ==================== CRUD Operations ====================
    
    /**
     * Register a new user
     */
    public boolean registerUser(User user) {
        String query = "INSERT INTO users (name, email, password, bio) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, hashPassword(user.getPassword())); // Hash password
            pstmt.setString(4, user.getBio());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Get generated ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
                System.out.println("✅ User registered successfully: " + user.getName());
                return true;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error registering user: " + e.getMessage());
            if (e.getErrorCode() == 1062) { // Duplicate entry error
                System.out.println("Email already exists!");
            }
        }
        return false;
    }
    
    /**
     * Login user
     */
    public User loginUser(String email, String password) {
        String query = "SELECT * FROM users WHERE email = ? AND password = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setString(1, email);
            pstmt.setString(2, hashPassword(password));
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = extractUserFromResultSet(rs);
                System.out.println("✅ User logged in: " + user.getName());
                return user;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error logging in: " + e.getMessage());
        }
        System.out.println("❌ Invalid email or password");
        return null;
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(int userId) {
        String query = "SELECT * FROM users WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting user: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get user by email
     */
    public User getUserByEmail(String email) {
        String query = "SELECT * FROM users WHERE email = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting user: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Update user profile
     */
    public boolean updateUser(User user) {
        String query = "UPDATE users SET name = ?, bio = ?, profile_picture = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getBio());
            pstmt.setString(3, user.getProfilePicture());
            pstmt.setInt(4, user.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error updating user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Update password
     */
    public boolean updatePassword(int userId, String oldPassword, String newPassword) {
        // First verify old password
        String verifyQuery = "SELECT * FROM users WHERE id = ? AND password = ?";
        String updateQuery = "UPDATE users SET password = ? WHERE id = ?";
        
        try {
            // Verify old password
            PreparedStatement verifyStmt = connection.prepareStatement(verifyQuery);
            verifyStmt.setInt(1, userId);
            verifyStmt.setString(2, hashPassword(oldPassword));
            ResultSet rs = verifyStmt.executeQuery();
            
            if (!rs.next()) {
                System.out.println("❌ Old password is incorrect");
                return false;
            }
            
            // Update with new password
            PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
            updateStmt.setString(1, hashPassword(newPassword));
            updateStmt.setInt(2, userId);
            
            int affectedRows = updateStmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error updating password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete user account
     */
    public boolean deleteUser(int userId) {
        String query = "DELETE FROM users WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error deleting user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Search users by name
     */
    public List<User> searchUsers(String searchTerm) {
        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM users WHERE name LIKE ? OR email LIKE ? LIMIT 20";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + searchTerm + "%");
            pstmt.setString(2, "%" + searchTerm + "%");
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error searching users: " + e.getMessage());
        }
        
        return users;
    }
    
    /**
     * Get all users (except current user)
     */
    public List<User> getAllUsers(int excludeUserId) {
        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM users WHERE id != ? ORDER BY name";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, excludeUserId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting users: " + e.getMessage());
        }
        
        return users;
    }
    
    /**
     * Check if email exists
     */
    public boolean emailExists(String email) {
        String query = "SELECT id FROM users WHERE email = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            return rs.next();
            
        } catch (SQLException e) {
            System.out.println("❌ Error checking email: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Helper method to extract User from ResultSet
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setProfilePicture(rs.getString("profile_picture"));
        user.setBio(rs.getString("bio"));
        
        if (rs.getTimestamp("created_at") != null) {
            user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        
        return user;
    }
}
