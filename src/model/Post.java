/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Post {
    private int id;
    private int userId;
    private String content;
    private String imagePath;
    private String privacy; // public, friends, private
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // For displaying with user info
    private User user;
    private int likesCount;
    private int commentsCount;
    private List<Comment> comments;
    private List<Like> likes;
    
    // Default Constructor
    public Post() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.comments = new ArrayList<>();
        this.likes = new ArrayList<>();
        this.privacy = "public";
    }
    
    // Constructor with essential fields
    public Post(int userId, String content) {
        this.userId = userId;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.comments = new ArrayList<>();
        this.likes = new ArrayList<>();
        this.privacy = "public";
    }
    
    // Constructor with all fields
    public Post(int id, int userId, String content, String imagePath, 
                String privacy, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.content = content;
        this.imagePath = imagePath;
        this.privacy = privacy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.comments = new ArrayList<>();
        this.likes = new ArrayList<>();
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
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getPrivacy() {
        return privacy;
    }
    
    public void setPrivacy(String privacy) {
        this.privacy = privacy;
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
    
    public int getLikesCount() {
        return likesCount;
    }
    
    public void setLikesCount(int likesCount) {
        this.likesCount = likesCount;
    }
    
    public int getCommentsCount() {
        return commentsCount;
    }
    
    public void setCommentsCount(int commentsCount) {
        this.commentsCount = commentsCount;
    }
    
    public List<Comment> getComments() {
        return comments;
    }
    
    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }
    
    public List<Like> getLikes() {
        return likes;
    }
    
    public void setLikes(List<Like> likes) {
        this.likes = likes;
    }
    
    // Helper methods
    public void addComment(Comment comment) {
        this.comments.add(comment);
        this.commentsCount++;
    }
    
    public void removeComment(Comment comment) {
        this.comments.remove(comment);
        this.commentsCount--;
    }
    
    public void addLike(Like like) {
        this.likes.add(like);
        this.likesCount++;
    }
    
    public void removeLike(Like like) {
        this.likes.remove(like);
        this.likesCount--;
    }
    
    public boolean isLikedByUser(int userId) {
        return likes.stream().anyMatch(like -> like.getUserId() == userId);
    }
    
    @Override
    public String toString() {
        return "Post{" +
                "id=" + id +
                ", userId=" + userId +
                ", content='" + content + '\'' +
                ", privacy='" + privacy + '\'' +
                ", likes=" + likesCount +
                ", comments=" + commentsCount +
                ", createdAt=" + createdAt +
                '}';
    }
}
