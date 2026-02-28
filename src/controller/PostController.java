/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import model.User;
import model.Post;
import model.Comment;
import model.Like;
import model.Notification;
import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostController {
    
    private Connection connection;
    private UserController userController;
    private NotificationController notificationController;
    
    public PostController() {
        this.connection = DatabaseConnection.getConnection();
        this.userController = new UserController();
        this.notificationController = new NotificationController();
    }
    
    // ==================== Post Operations ====================
    
    /**
     * Create a new post
     */
    public boolean createPost(Post post) {
        String query = "INSERT INTO posts (user_id, content, image_path, privacy) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, post.getUserId());
            pstmt.setString(2, post.getContent());
            pstmt.setString(3, post.getImagePath());
            pstmt.setString(4, post.getPrivacy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    post.setId(rs.getInt(1));
                }
                System.out.println("✅ Post created successfully");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error creating post: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get post by ID
     */
    public Post getPostById(int postId) {
        String query = "SELECT p.*, " +
                       "(SELECT COUNT(*) FROM likes WHERE post_id = p.id) as likes_count, " +
                       "(SELECT COUNT(*) FROM comments WHERE post_id = p.id) as comments_count " +
                       "FROM posts p WHERE p.id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Post post = extractPostFromResultSet(rs);
                
                // Load post stats
                post.setLikesCount(rs.getInt("likes_count"));
                post.setCommentsCount(rs.getInt("comments_count"));
                
                // Load user info
                post.setUser(userController.getUserById(post.getUserId()));
                
                return post;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting post: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get news feed for a user
     */
    public List<Post> getNewsFeed(int userId, int limit, int offset) {
        List<Post> posts = new ArrayList<>();
        String query = "SELECT p.*, " +
                       "u.name as user_name, u.profile_picture as user_profile_pic, " +
                       "(SELECT COUNT(*) FROM likes WHERE post_id = p.id) as likes_count, " +
                       "(SELECT COUNT(*) FROM comments WHERE post_id = p.id) as comments_count, " +
                       "EXISTS(SELECT 1 FROM likes WHERE post_id = p.id AND user_id = ?) as user_liked " +
                       "FROM posts p " +
                       "JOIN users u ON p.user_id = u.id " +
                       "WHERE p.privacy = 'public' " +
                       "OR (p.privacy = 'friends' AND EXISTS(" +
                       "    SELECT 1 FROM friends f WHERE " +
                       "    ((f.user_id = ? AND f.friend_id = p.user_id) OR " +
                       "     (f.friend_id = ? AND f.user_id = p.user_id)) " +
                       "    AND f.status = 'accepted')) " +
                       "OR p.user_id = ? " +
                       "ORDER BY p.created_at DESC " +
                       "LIMIT ? OFFSET ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId); // for user_liked check
            pstmt.setInt(2, userId); // for friends check
            pstmt.setInt(3, userId); // for friends check
            pstmt.setInt(4, userId); // for own posts
            pstmt.setInt(5, limit);
            pstmt.setInt(6, offset);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Post post = extractPostFromResultSet(rs);
                post.setLikesCount(rs.getInt("likes_count"));
                post.setCommentsCount(rs.getInt("comments_count"));
                
                // Set user info
                User user = new User();
                user.setId(post.getUserId());
                user.setName(rs.getString("user_name"));
                user.setProfilePicture(rs.getString("user_profile_pic"));
                post.setUser(user);
                
                posts.add(post);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting news feed: " + e.getMessage());
        }
        
        return posts;
    }
    
    /**
     * Get posts by user
     */
    public List<Post> getPostsByUser(int userId, int viewerId) {
        List<Post> posts = new ArrayList<>();
        String query = "SELECT p.*, " +
                       "(SELECT COUNT(*) FROM likes WHERE post_id = p.id) as likes_count, " +
                       "(SELECT COUNT(*) FROM comments WHERE post_id = p.id) as comments_count " +
                       "FROM posts p " +
                       "WHERE p.user_id = ? " +
                       "AND (p.privacy = 'public' " +
                       "     OR (p.privacy = 'friends' AND EXISTS(" +
                       "         SELECT 1 FROM friends f WHERE " +
                       "         ((f.user_id = ? AND f.friend_id = p.user_id) OR " +
                       "          (f.friend_id = ? AND f.user_id = p.user_id)) " +
                       "         AND f.status = 'accepted')) " +
                       "     OR p.privacy = 'private' AND ? = p.user_id) " +
                       "ORDER BY p.created_at DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, viewerId);
            pstmt.setInt(3, viewerId);
            pstmt.setInt(4, viewerId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Post post = extractPostFromResultSet(rs);
                post.setLikesCount(rs.getInt("likes_count"));
                post.setCommentsCount(rs.getInt("comments_count"));
                posts.add(post);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting user posts: " + e.getMessage());
        }
        
        return posts;
    }
    
    /**
     * Update post
     */
    public boolean updatePost(Post post) {
        String query = "UPDATE posts SET content = ?, image_path = ?, privacy = ? WHERE id = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setString(1, post.getContent());
            pstmt.setString(2, post.getImagePath());
            pstmt.setString(3, post.getPrivacy());
            pstmt.setInt(4, post.getId());
            pstmt.setInt(5, post.getUserId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error updating post: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete post
     */
    public boolean deletePost(int postId, int userId) {
        String query = "DELETE FROM posts WHERE id = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, postId);
            pstmt.setInt(2, userId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error deleting post: " + e.getMessage());
            return false;
        }
    }
    
    // ==================== Like Operations ====================
    
    /**
     * Like a post - مع إضافة إشعار
     */
    public boolean likePost(int userId, int postId) {
        String query = "INSERT INTO likes (user_id, post_id) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, postId);
            
            pstmt.executeUpdate();
            
            // ✅ إرسال إشعار لصاحب المنشور
            Post post = getPostById(postId);
            if (post != null && post.getUserId() != userId) {
                User liker = userController.getUserById(userId);
                
                if (liker != null) {
                    Notification notification = new Notification();
                    notification.setUserId(post.getUserId());
                    notification.setType("like");
                    notification.setContent(liker.getName() + " liked your post");
                    notification.setReferenceId(postId);
                    
                    notificationController.createNotification(notification);
                }
            }
            
            System.out.println("✅ Post liked");
            return true;
            
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                System.out.println("Already liked");
                return false;
            }
            System.out.println("❌ Error liking post: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Unlike a post
     */
    public boolean unlikePost(int userId, int postId) {
        String query = "DELETE FROM likes WHERE user_id = ? AND post_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, postId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error unliking post: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if user liked post
     */
    public boolean hasUserLiked(int userId, int postId) {
        String query = "SELECT id FROM likes WHERE user_id = ? AND post_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, postId);
            ResultSet rs = pstmt.executeQuery();
            
            return rs.next();
            
        } catch (SQLException e) {
            System.out.println("❌ Error checking like: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get likes for a post
     */
    public List<Like> getLikesForPost(int postId) {
        List<Like> likes = new ArrayList<>();
        String query = "SELECT l.*, u.name as user_name, u.profile_picture " +
                       "FROM likes l JOIN users u ON l.user_id = u.id " +
                       "WHERE l.post_id = ? ORDER BY l.created_at DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Like like = new Like();
                like.setId(rs.getInt("id"));
                like.setUserId(rs.getInt("user_id"));
                like.setPostId(rs.getInt("post_id"));
                like.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                // Set user info
                User user = new User();
                user.setId(like.getUserId());
                user.setName(rs.getString("user_name"));
                user.setProfilePicture(rs.getString("profile_picture"));
                like.setUser(user);
                
                likes.add(like);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting likes: " + e.getMessage());
        }
        
        return likes;
    }
    
    // ==================== Comment Operations ====================
    
    /**
     * Add comment to post - مع إضافة إشعار
     */
    public boolean addComment(Comment comment) {
        String query = "INSERT INTO comments (user_id, post_id, content) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, comment.getUserId());
            pstmt.setInt(2, comment.getPostId());
            pstmt.setString(3, comment.getContent());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    comment.setId(rs.getInt(1));
                }
                
                // ✅ إرسال إشعار لصاحب المنشور
                Post post = getPostById(comment.getPostId());
                if (post != null && post.getUserId() != comment.getUserId()) {
                    User commenter = userController.getUserById(comment.getUserId());
                    
                    if (commenter != null) {
                        String shortContent = comment.getContent();
                        if (shortContent.length() > 30) {
                            shortContent = shortContent.substring(0, 30) + "...";
                        }
                        
                        Notification notification = new Notification();
                        notification.setUserId(post.getUserId());
                        notification.setType("comment");
                        notification.setContent(commenter.getName() + " commented on your post: " + shortContent);
                        notification.setReferenceId(comment.getPostId());
                        
                        notificationController.createNotification(notification);
                    }
                }
                
                System.out.println("✅ Comment added");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error adding comment: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get comments for a post
     */
    public List<Comment> getCommentsForPost(int postId) {
        List<Comment> comments = new ArrayList<>();
        String query = "SELECT c.*, u.name as user_name, u.profile_picture " +
                       "FROM comments c JOIN users u ON c.user_id = u.id " +
                       "WHERE c.post_id = ? ORDER BY c.created_at DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Comment comment = new Comment();
                comment.setId(rs.getInt("id"));
                comment.setUserId(rs.getInt("user_id"));
                comment.setPostId(rs.getInt("post_id"));
                comment.setContent(rs.getString("content"));
                comment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                // Set user info
                User user = new User();
                user.setId(comment.getUserId());
                user.setName(rs.getString("user_name"));
                user.setProfilePicture(rs.getString("profile_picture"));
                comment.setUser(user);
                
                comments.add(comment);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error getting comments: " + e.getMessage());
        }
        
        return comments;
    }
    
    /**
     * Delete comment
     */
    public boolean deleteComment(int commentId, int userId) {
        String query = "DELETE FROM comments WHERE id = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            
            pstmt.setInt(1, commentId);
            pstmt.setInt(2, userId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.out.println("❌ Error deleting comment: " + e.getMessage());
            return false;
        }
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Helper method to extract Post from ResultSet
     */
    private Post extractPostFromResultSet(ResultSet rs) throws SQLException {
        Post post = new Post();
        post.setId(rs.getInt("id"));
        post.setUserId(rs.getInt("user_id"));
        post.setContent(rs.getString("content"));
        post.setImagePath(rs.getString("image_path"));
        post.setPrivacy(rs.getString("privacy"));
        
        if (rs.getTimestamp("created_at") != null) {
            post.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            post.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        
        return post;
    }
    

    
public boolean updateComment(Comment comment) {
    String query = "UPDATE comments SET content = ? WHERE id = ? AND user_id = ?";
    
    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
        
        pstmt.setString(1, comment.getContent());
        pstmt.setInt(2, comment.getId());
        pstmt.setInt(3, comment.getUserId());
        
        int affectedRows = pstmt.executeUpdate();
        
        if (affectedRows > 0) {
            System.out.println("✅ Comment updated successfully");
            return true;
        }
    } catch (SQLException e) {
        System.out.println("❌ Error updating comment: " + e.getMessage());
    }
    return false;
}
}