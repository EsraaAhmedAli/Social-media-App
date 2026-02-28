
package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import controller.NotificationController;
import controller.PostController;
import controller.UserController;
import model.Notification;
import model.User;
import model.Post;
import utils.AlertUtils;
import utils.ImageUtils;
import utils.DateUtils;
import java.util.List;

public class NotificationsView {
    
    private Stage stage;
    private User currentUser;
    
    private NotificationController notificationController;
    private PostController postController;
    private UserController userController;
    
    private VBox notificationsContainer;
    private Label unreadCountLabel;
    
    public NotificationsView(User currentUser) {
        this.currentUser = currentUser;
        this.notificationController = new NotificationController();
        this.postController = new PostController();
        this.userController = new UserController();
    }
    
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Notifications");
        stage.setMaximized(true);
        
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f0f2f5;");
        
        // Header
        VBox header = createHeader();
        mainLayout.setTop(header);
        
        // Center content
        VBox centerContent = createCenterContent();
        mainLayout.setCenter(centerContent);
        
        Scene scene = new Scene(mainLayout, 900, 700);
        stage.setScene(scene);
        stage.show();
    }
    
    /**
     * Create header
     */
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #4267B2; -fx-padding: 10px;");
        
        HBox headerContent = new HBox(20);
        headerContent.setAlignment(Pos.CENTER_LEFT);
        
        // Back button
        Button backBtn = new Button("← Back");
        backBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> stage.close());
        
        // Logo
        Label logo = new Label("📱 SocialApp");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        
        // Title
        Label title = new Label("Notifications");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 0 0 0 20px;");
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Mark all as read button
        Button markAllBtn = new Button("Mark All as Read");
        markAllBtn.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: #4267B2;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 6px 12px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        markAllBtn.setOnAction(e -> markAllAsRead());
        
        // User info
        Label welcomeLabel = new Label("Welcome, " + currentUser.getName());
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 0 0 0 10px;");
        
        headerContent.getChildren().addAll(backBtn, logo, title, spacer, markAllBtn, welcomeLabel);
        header.getChildren().add(headerContent);
        
        return header;
    }
    
    /**
     * Create center content
     */
    private VBox createCenterContent() {
        VBox center = new VBox(20);
        center.setStyle("-fx-padding: 20px;");
        center.setAlignment(Pos.TOP_CENTER);
        
        // Summary
        HBox summaryBox = new HBox(20);
        summaryBox.setAlignment(Pos.CENTER_LEFT);
        summaryBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 15px 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);"
        );
        summaryBox.setMaxWidth(800);
        
        Label summaryTitle = new Label("Notifications");
        summaryTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        unreadCountLabel = new Label();
        unreadCountLabel.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 2px 8px;" +
            "-fx-background-radius: 10px;"
        );
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        summaryBox.getChildren().addAll(summaryTitle, unreadCountLabel, spacer);
        
        // Notifications container
        notificationsContainer = new VBox(10);
        notificationsContainer.setStyle("-fx-padding: 10px 0;");
        notificationsContainer.setMaxWidth(800);
        
        ScrollPane scrollPane = new ScrollPane(notificationsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(500);
        
        // Load notifications
        loadNotifications();
        
        center.getChildren().addAll(summaryBox, scrollPane);
        
        return center;
    }
    
    /**
     * Load notifications
     */
    private void loadNotifications() {
        notificationsContainer.getChildren().clear();
        
        List<Notification> notifications = notificationController.getUserNotifications(currentUser.getId());
        int unreadCount = notificationController.getUnreadCount(currentUser.getId());
        
        // Update unread count
        unreadCountLabel.setText(unreadCount + " unread");
        
        if (notifications.isEmpty()) {
            VBox emptyBox = new VBox(20);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-padding: 50px;" +
                "-fx-background-radius: 10px;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);"
            );
            
            Label emptyLabel = new Label("No notifications yet");
            emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #666;");
            
            emptyBox.getChildren().add(emptyLabel);
            notificationsContainer.getChildren().add(emptyBox);
        } else {
            for (Notification notification : notifications) {
                VBox notificationBox = createNotificationBox(notification);
                notificationsContainer.getChildren().add(notificationBox);
            }
        }
    }
    
    /**
     * Create notification box
     */
    private VBox createNotificationBox(Notification notification) {
        VBox box = new VBox(10);
        
        // Different style for unread notifications
        String bgColor = notification.isRead() ? "white" : "#f0f7ff";
        String borderColor = notification.isRead() ? "#e0e0e0" : "#4267B2";
        
        box.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-padding: 15px;" +
            "-fx-background-radius: 8px;" +
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-width: " + (notification.isRead() ? "1px" : "2px") + ";" +
            "-fx-border-radius: 8px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 0);"
        );
        
        HBox contentRow = new HBox(15);
        contentRow.setAlignment(Pos.CENTER_LEFT);
        
        // Icon based on notification type
        Label iconLabel = new Label();
        iconLabel.setStyle("-fx-font-size: 24px; -fx-min-width: 40px; -fx-alignment: center;");
        
        switch (notification.getType()) {
            case "like":
                iconLabel.setText("❤️");
                break;
            case "comment":
                iconLabel.setText("💬");
                break;
            case "friend_request":
                iconLabel.setText("👥");
                break;
            case "friend_accept":
                iconLabel.setText("✅");
                break;
            default:
                iconLabel.setText("🔔");
                break;
        }
        
        // Content
        VBox textContent = new VBox(5);
        textContent.setAlignment(Pos.CENTER_LEFT);
        
        Label contentLabel = new Label(notification.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #333;" +
            "-fx-font-weight: " + (notification.isRead() ? "normal" : "bold") + ";"
        );
        
        Label timeLabel = new Label(DateUtils.getRelativeTime(notification.getCreatedAt()));
        timeLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        
        textContent.getChildren().addAll(contentLabel, timeLabel);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Mark as read button (for unread)
        Button markReadBtn = null;
        if (!notification.isRead()) {
            markReadBtn = new Button("Mark as Read");
            markReadBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #4267B2;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: #4267B2;" +
                "-fx-border-radius: 12px;" +
                "-fx-border-width: 1px;" +
                "-fx-padding: 3px 10px;"
            );
            
            Button finalMarkReadBtn = markReadBtn;
            markReadBtn.setOnAction(e -> {
                if (notificationController.markAsRead(notification.getId())) {
                    loadNotifications(); // Refresh
                }
            });
        }
        
        contentRow.getChildren().addAll(iconLabel, textContent, spacer);
        if (markReadBtn != null) {
            contentRow.getChildren().add(markReadBtn);
        }
        
        box.getChildren().add(contentRow);
        
        // Make clickable to view related content
        box.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                openRelatedContent(notification);
            }
        });
        
        return box;
    }
    
    /**
     * Open related content (post or profile)
     */
    private void openRelatedContent(Notification notification) {
        switch (notification.getType()) {
            case "like":
            case "comment":
                // Open the post
                Post post = postController.getPostById(notification.getReferenceId());
                if (post != null) {
                    // You can create a PostDetailView or show comment dialog
                    // For now, just show a message
                    AlertUtils.showInfo("Post", "Viewing post: " + post.getContent());
                }
                break;
                
            case "friend_request":
            case "friend_accept":
                // Open the user's profile
                User user = userController.getUserById(notification.getReferenceId());
                if (user != null) {
                    ProfileView profileView = new ProfileView(currentUser, user);
                    profileView.start(new Stage());
                }
                break;
        }
    }
    
    /**
     * Mark all notifications as read
     */
    private void markAllAsRead() {
        boolean confirm = AlertUtils.showConfirmation("Mark All as Read", 
            "Are you sure you want to mark all notifications as read?");
        
        if (confirm) {
            if (notificationController.markAllAsRead(currentUser.getId())) {
                AlertUtils.showSuccess("Success", "All notifications marked as read");
                loadNotifications(); // Refresh
            }
        }
    }
}