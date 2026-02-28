
package model;


import java.time.LocalDateTime;

public class Like {
    private int id;
    private int userId;
    private int postId;
    private LocalDateTime createdAt;
    
    // For displaying with user info
    private User user;
    
    // Default Constructor
    public Like() {
        this.createdAt = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public Like(int userId, int postId) {
        this.userId = userId;
        this.postId = postId;
        this.createdAt = LocalDateTime.now();
    }
    
    // Constructor with all fields
    public Like(int id, int userId, int postId, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.postId = postId;
        this.createdAt = createdAt;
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
    }
    
    public int getPostId() {
        return postId;
    }
    
    public void setPostId(int postId) {
        this.postId = postId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Like like = (Like) obj;
        return userId == like.userId && postId == like.postId;
    }
    
    @Override
    public int hashCode() {
        return 31 * userId + postId;
    }
    
    @Override
    public String toString() {
        return "Like{" +
                "id=" + id +
                ", userId=" + userId +
                ", postId=" + postId +
                ", createdAt=" + createdAt +
                '}';
    }
}