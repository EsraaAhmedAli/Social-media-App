/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;



import java.time.LocalDateTime;

public class PrivacySettings {
    private int id;
    private int userId;
    private String defaultPostPrivacy; // public, friends, private
    private String whoCanSendRequests; // everyone, friends_of_friends, no_one
    private String profileVisibility; // public, friends, private
    private String whoCanComment; // everyone, friends, no_one
    private String friendsListVisibility; // public, friends, private
    private String taggingPermission; // everyone, friends, no_one
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public PrivacySettings() {
        this.defaultPostPrivacy = "public";
        this.whoCanSendRequests = "everyone";
        this.profileVisibility = "public";
        this.whoCanComment = "everyone";
        this.friendsListVisibility = "friends";
        this.taggingPermission = "everyone";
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
    
    public String getDefaultPostPrivacy() {
        return defaultPostPrivacy;
    }
    
    public void setDefaultPostPrivacy(String defaultPostPrivacy) {
        this.defaultPostPrivacy = defaultPostPrivacy;
    }
    
    public String getWhoCanSendRequests() {
        return whoCanSendRequests;
    }
    
    public void setWhoCanSendRequests(String whoCanSendRequests) {
        this.whoCanSendRequests = whoCanSendRequests;
    }
    
    public String getProfileVisibility() {
        return profileVisibility;
    }
    
    public void setProfileVisibility(String profileVisibility) {
        this.profileVisibility = profileVisibility;
    }
    
    public String getWhoCanComment() {
        return whoCanComment;
    }
    
    public void setWhoCanComment(String whoCanComment) {
        this.whoCanComment = whoCanComment;
    }
    
    public String getFriendsListVisibility() {
        return friendsListVisibility;
    }
    
    public void setFriendsListVisibility(String friendsListVisibility) {
        this.friendsListVisibility = friendsListVisibility;
    }
    
    public String getTaggingPermission() {
        return taggingPermission;
    }
    
    public void setTaggingPermission(String taggingPermission) {
        this.taggingPermission = taggingPermission;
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
}