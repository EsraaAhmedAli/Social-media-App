/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.time.LocalDateTime;

public class Friend {
    private int id;
    private int userId;
    private int friendId;
    private String status; // pending, accepted, rejected
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // For displaying with user info
    private User user;
    private User friend;
    
    // Default Constructor
    public Friend() {
        this.status = "pending";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public Friend(int userId, int friendId) {
        this.userId = userId;
        this.friendId = friendId;
        this.status = "pending";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Constructor with all fields
    public Friend(int id, int userId, int friendId, String status, 
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.friendId = friendId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
        this.updatedAt = LocalDateTime.now();
    }
    
    public int getFriendId() {
        return friendId;
    }
    
    public void setFriendId(int friendId) {
        this.friendId = friendId;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public User getFriend() {
        return friend;
    }
    
    public void setFriend(User friend) {
        this.friend = friend;
    }
    
    // Helper methods
    public boolean isPending() {
        return "pending".equals(status);
    }
    
    public boolean isAccepted() {
        return "accepted".equals(status);
    }
    
    public boolean isRejected() {
        return "rejected".equals(status);
    }
    
    public void accept() {
        this.status = "accepted";
        this.updatedAt = LocalDateTime.now();
    }
    
    public void reject() {
        this.status = "rejected";
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Friend{" +
                "id=" + id +
                ", userId=" + userId +
                ", friendId=" + friendId +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}