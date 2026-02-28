/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

import controller.PrivacyController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.Modality;
import controller.PostController;
import controller.UserController;
import controller.FriendController;
import controller.NotificationController;
import model.Post;
import model.User;
import model.Comment;
import utils.AlertUtils;
import utils.ImageUtils;
import utils.DateUtils;

import java.io.File;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.image.Image;

public class MainView extends Application {
    
    private Stage primaryStage;
    private User currentUser;
    
    // Controllers
    private PostController postController;
    private UserController userController;
    private FriendController friendController;
    
    // UI Components
    private VBox newsFeedContainer;
    private ScrollPane scrollPane;
    private Label welcomeLabel;
    private int currentPage = 0;
    private static final int POSTS_PER_PAGE = 10;
    
    public MainView(User currentUser) {
        this.currentUser = currentUser;
        this.postController = new PostController();
        this.userController = new UserController();
        this.friendController = new FriendController();
    }
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Social Media App - News Feed");
        primaryStage.setMaximized(true);
        
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f0f2f5;");
        
        // Header
        VBox header = createHeader();
        
        // Sidebar
        VBox sidebar = createSidebar();
        
        // Center content
        VBox centerContent = createCenterContent();
        
        // Right sidebar
        VBox rightSidebar = createRightSidebar();
        
        mainLayout.setTop(header);
        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(centerContent);
        mainLayout.setRight(rightSidebar);
        
        Scene scene = new Scene(mainLayout, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        loadNewsFeed();
    }
    
 
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #4267B2;");
        header.setPadding(new Insets(10, 20, 10, 20));
        
        HBox headerContent = new HBox(20);
        headerContent.setAlignment(Pos.CENTER_LEFT);
        
        // Logo
        Label logo = new Label("📱 SocialApp");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        
        // Search box
        HBox searchBox = new HBox(5);
        searchBox.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-padding: 5px 10px;");
        
        TextField searchField = new TextField();
        searchField.setPromptText("Search...");
        searchField.setPrefWidth(250);
        searchField.setStyle("-fx-background-color: transparent; -fx-border: none; -fx-text-fill: #333; -fx-prompt-text-fill: #999;");
        
        Button searchBtn = new Button("🔍");
        searchBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        searchBtn.setOnAction(e -> performSearch(searchField.getText()));
        
        searchBox.getChildren().addAll(searchField, searchBtn);
        
        // Navigation buttons
        HBox navBox = new HBox(10);
        navBox.setAlignment(Pos.CENTER);
        
        Button homeBtn = createNavButton("🏠", "Home");
        Button profileBtn = createNavButton("👤", "Profile");
        Button friendsBtn = createNavButton("👥", "Friends");
       
        
        homeBtn.setOnAction(e -> loadNewsFeed());
        profileBtn.setOnAction(e -> openProfile());
        friendsBtn.setOnAction(e -> openFriends());
       
        // زر الإشعارات
        Button notificationsBtn = createNavButton("🔔", "Notifications");
        
        // الحصول على عدد الإشعارات غير المقروءة
        NotificationController notifController = new NotificationController();
        int unreadCount = notifController.getUnreadCount(currentUser.getId());
        
        // إنشاء StackPane للزر مع badge
        StackPane notificationStack = new StackPane();
        
        // تعديل شكل زر الإشعارات
        notificationsBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 8px 15px;"
        );
        
        notificationsBtn.setOnAction(e -> {
            NotificationsView notificationsView = new NotificationsView(currentUser);
            notificationsView.start(new Stage());
        });
        
        
        if (unreadCount > 0) {
            Label badge = new Label(String.valueOf(unreadCount));
            badge.setStyle(
                "-fx-background-color: red;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 18px;" +
                "-fx-min-height: 18px;" +
                "-fx-background-radius: 9px;" +
                "-fx-alignment: center;" +
                "-fx-padding: 2px;"
            );
            
            
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(-5, -5, 0, 0));
            
            notificationStack.getChildren().addAll(notificationsBtn, badge);
        } else {
            notificationStack.getChildren().add(notificationsBtn);
        }
        
       
        navBox.getChildren().addAll(homeBtn, profileBtn, friendsBtn, notificationStack);
        
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // User info
        HBox userBox = new HBox(10);
        userBox.setAlignment(Pos.CENTER);
        
        ImageView profilePic = new ImageView();
        profilePic.setFitWidth(35);
        profilePic.setFitHeight(35);
        profilePic.setStyle("-fx-background-radius: 17.5px; -fx-border-radius: 17.5px; -fx-border-color: white; -fx-border-width: 2px;");
        
        if (currentUser.getProfilePicture() != null) {
            ImageUtils.setImage(profilePic, currentUser.getProfilePicture());
        } else {
            profilePic.setImage(ImageUtils.getDefaultProfileImage());
        }
        
        Label nameLabel = new Label(currentUser.getName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 13px; -fx-cursor: hand; -fx-border-color: white; -fx-border-radius: 4px; -fx-border-width: 1px; -fx-padding: 4px 10px;");
        logoutBtn.setOnAction(e -> logout());
        
        userBox.getChildren().addAll(profilePic, nameLabel, logoutBtn);
        
       
        headerContent.getChildren().addAll(logo, searchBox, navBox, spacer, userBox);
        header.getChildren().add(headerContent);
        
        return header;
    }
    
  
    private Button createNavButton(String icon, String text) {
        Button btn = new Button(icon + " " + text);
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 8px 15px;"
        );
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 8px 15px;")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 8px 15px;")
        );
        
        return btn;
    }
    
  
    private VBox createSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setStyle("-fx-background-color: white; -fx-padding: 20px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        sidebar.setPrefWidth(250);
        
        // User profile summary
        VBox profileSummary = new VBox(10);
        profileSummary.setAlignment(Pos.CENTER);
        profileSummary.setStyle("-fx-padding: 0 0 20 0; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
        
        ImageView profilePic = new ImageView();
        profilePic.setFitWidth(80);
        profilePic.setFitHeight(80);
        profilePic.setStyle("-fx-background-radius: 40px; -fx-border-radius: 40px; -fx-border-color: #4267B2; -fx-border-width: 2px;");
        
        if (currentUser.getProfilePicture() != null) {
            ImageUtils.setImage(profilePic, currentUser.getProfilePicture());
        } else {
            profilePic.setImage(ImageUtils.getDefaultProfileImage());
        }
        
        Label nameLabel = new Label(currentUser.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        Label emailLabel = new Label(currentUser.getEmail());
        emailLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        
        profileSummary.getChildren().addAll(profilePic, nameLabel, emailLabel);
        
        // Quick actions
        VBox quickActions = new VBox(10);
        quickActions.setStyle("-fx-padding: 20 0 0 0;");
        
        Label quickActionsTitle = new Label("QUICK ACTIONS");
        quickActionsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #666; -fx-font-size: 12px;");
        
        Button createPostBtn = createSidebarButton("📝", "Create Post");
        Button viewProfileBtn = createSidebarButton("👤", "View Profile");
        Button findFriendsBtn = createSidebarButton("🔍", "Find Friends");
        Button settingsBtn = createSidebarButton("⚙", "Settings");
        
        createPostBtn.setOnAction(e -> showCreatePostDialog());
        viewProfileBtn.setOnAction(e -> openProfile());
        findFriendsBtn.setOnAction(e -> openFindFriends());
        settingsBtn.setOnAction(e -> openPrivacySettings());
        
        quickActions.getChildren().addAll(
            quickActionsTitle,
            createPostBtn,
            viewProfileBtn,
            findFriendsBtn,
            settingsBtn
        );
        
        sidebar.getChildren().addAll(profileSummary, quickActions);
        
        return sidebar;
    }
    
   
    private Button createSidebarButton(String icon, String text) {
        Button btn = new Button(icon + "  " + text);
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #333;" +
            "-fx-font-size: 14px;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10px 15px;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-pref-width: 200px;"
        );
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: #f0f2f5; -fx-text-fill: #333; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 10px 15px; -fx-alignment: CENTER_LEFT; -fx-pref-width: 200px;")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #333; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 10px 15px; -fx-alignment: CENTER_LEFT; -fx-pref-width: 200px;")
        );
        
        return btn;
    }
    
    /**
     * Create center content
     */
    private VBox createCenterContent() {
        VBox center = new VBox(20);
        center.setStyle("-fx-padding: 20px;");
        
        welcomeLabel = new Label("Welcome back, " + currentUser.getName() + "!");
        welcomeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        VBox quickPostBox = createQuickPostBox();
        
        newsFeedContainer = new VBox(20);
        newsFeedContainer.setStyle("-fx-padding: 20px 0;");
        
        scrollPane = new ScrollPane(newsFeedContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        scrollPane.vvalueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.doubleValue() > 0.8) {
                loadMorePosts();
            }
        });
        
        center.getChildren().addAll(welcomeLabel, quickPostBox, scrollPane);
        
        return center;
    }
    
   
    private VBox createQuickPostBox() {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        
        HBox inputRow = new HBox(10);
        inputRow.setAlignment(Pos.CENTER_LEFT);
        
        ImageView userPic = new ImageView();
        userPic.setFitWidth(40);
        userPic.setFitHeight(40);
        userPic.setStyle("-fx-background-radius: 20px; -fx-border-radius: 20px;");
        
        if (currentUser.getProfilePicture() != null) {
            ImageUtils.setImage(userPic, currentUser.getProfilePicture());
        } else {
            userPic.setImage(ImageUtils.getDefaultProfileImage());
        }
        
        TextField postInput = new TextField();
        postInput.setPromptText("What's on your mind, " + currentUser.getName() + "?");
        postInput.setPrefHeight(40);
        postInput.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 20px; -fx-padding: 0 15px; -fx-text-fill: #333; -fx-prompt-text-fill: #999;");
        HBox.setHgrow(postInput, Priority.ALWAYS);
        
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        
     
        Button photoBtn = new Button("📷 Photo");
        photoBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-cursor: hand; -fx-font-size: 14px;");
        
     
        photoBtn.setOnAction(e -> {
            File selectedFile = ImageUtils.chooseImage(primaryStage);
            if (selectedFile != null) {
                try {
                 
                    String imagePath = ImageUtils.savePostImage(selectedFile, 0); // 0 يعني post جديد
                    if (imagePath != null) {
                      
                        AlertUtils.showInfo("Image Selected", "Image selected: " + selectedFile.getName());
                        
                      
                        showCreatePostDialogWithImage(imagePath);
                    }
                } catch (Exception ex) {
                    AlertUtils.showException("Error", "Failed to process image", ex);
                }
            }
        });
        
        Button postBtn = new Button("Post");
        postBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8px 20px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        postBtn.setOnAction(e -> {
            if (!postInput.getText().isEmpty()) {
                showCreatePostDialog();
                postInput.clear();
            }
        });
        
        actions.getChildren().addAll(photoBtn, postBtn);
        
        inputRow.getChildren().addAll(userPic, postInput);
        box.getChildren().addAll(inputRow, actions);
        
        return box;
    }
    
   
    private void showCreatePostDialogWithImage(String imagePath) {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Create Post");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(500);
        
        Label titleLabel = new Label("Create New Post");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        // Privacy selector
        HBox privacyBox = new HBox(10);
        privacyBox.setAlignment(Pos.CENTER_LEFT);
        
        Label privacyLabel = new Label("Privacy:");
        privacyLabel.setStyle("-fx-text-fill: #333;");
        
        ComboBox<String> privacyCombo = new ComboBox<>();
        privacyCombo.getItems().addAll("Public", "Friends Only", "Private");
        privacyCombo.setValue("Public");
        privacyCombo.setStyle("-fx-text-fill: #333;");
        
        privacyBox.getChildren().addAll(privacyLabel, privacyCombo);
        
       
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("What's on your mind?");
        contentArea.setPrefRowCount(5);
        contentArea.setWrapText(true);
        contentArea.setStyle("-fx-text-fill: #333; -fx-prompt-text-fill: #999;");
        
       
        VBox imagePreviewBox = new VBox(10);
        imagePreviewBox.setStyle("-fx-padding: 10px; -fx-background-color: #f0f2f5; -fx-background-radius: 5px;");
        imagePreviewBox.setAlignment(Pos.CENTER);
        
        Label imageLabel = new Label("Selected Image:");
        imageLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
        
        ImageView previewImage = new ImageView();
        previewImage.setFitWidth(400);
        previewImage.setPreserveRatio(true);
        ImageUtils.setImage(previewImage, imagePath);
        previewImage.setStyle("-fx-border-color: #e0e0e0; -fx-border-width: 1px; -fx-border-radius: 5px;");
        
        Label pathLabel = new Label(imagePath.substring(imagePath.lastIndexOf("/") + 1));
        pathLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        
        imagePreviewBox.getChildren().addAll(imageLabel, previewImage, pathLabel);
        
     
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        Button postBtn = new Button("Post");
        postBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        buttonBox.getChildren().addAll(cancelBtn, postBtn);
        
        layout.getChildren().addAll(titleLabel, privacyBox, contentArea, imagePreviewBox, buttonBox);
        
        Scene scene = new Scene(layout);
        dialogStage.setScene(scene);
        
        cancelBtn.setOnAction(e -> dialogStage.close());
        
        postBtn.setOnAction(e -> {
            if (contentArea.getText().trim().isEmpty()) {
                AlertUtils.showWarning("Warning", "Please enter post content");
                return;
            }
            
            Post post = new Post();
            post.setUserId(currentUser.getId());
            post.setContent(contentArea.getText().trim());
            post.setImagePath(imagePath);
            
            String privacy = privacyCombo.getValue();
            switch (privacy) {
                case "Public":
                    post.setPrivacy("public");
                    break;
                case "Friends Only":
                    post.setPrivacy("friends");
                    break;
                case "Private":
                    post.setPrivacy("private");
                    break;
            }
            
            if (postController.createPost(post)) {
                AlertUtils.showSuccess("Success", "Post created successfully!");
                dialogStage.close();
                loadNewsFeed();
            } else {
                AlertUtils.showError("Error", "Failed to create post");
            }
        });
        
        dialogStage.showAndWait();
    }
    
   
    private VBox createRightSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setStyle("-fx-background-color: white; -fx-padding: 20px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        sidebar.setPrefWidth(300);
        
        // Friend requests
        VBox friendRequests = new VBox(10);
        
        Label requestsTitle = new Label("FRIEND REQUESTS");
        requestsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #666; -fx-font-size: 12px;");
        
        List<User> pendingRequests = friendController.getPendingRequests(currentUser.getId());
        
        if (pendingRequests.isEmpty()) {
            Label noRequests = new Label("No pending requests");
            noRequests.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");
            friendRequests.getChildren().add(noRequests);
        } else {
            for (User requester : pendingRequests) {
                VBox requestBox = createFriendRequestBox(requester);
                friendRequests.getChildren().add(requestBox);
            }
        }
        
        // Suggestions
        VBox suggestions = new VBox(10);
        suggestions.setStyle("-fx-padding: 20 0 0 0; -fx-border-color: #e0e0e0; -fx-border-width: 1 0 0 0;");
        
        Label suggestionsTitle = new Label("PEOPLE YOU MAY KNOW");
        suggestionsTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #666; -fx-font-size: 12px; -fx-padding: 10 0 0 0;");
        
        List<User> suggestedUsers = friendController.getFriendSuggestions(currentUser.getId(), 5);
        
        if (suggestedUsers.isEmpty()) {
            Label noSuggestions = new Label("No suggestions");
            noSuggestions.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");
            suggestions.getChildren().add(noSuggestions);
        } else {
            for (User user : suggestedUsers) {
                HBox suggestionBox = createSuggestionBox(user);
                suggestions.getChildren().add(suggestionBox);
            }
        }
        
        sidebar.getChildren().addAll(requestsTitle, friendRequests, suggestionsTitle, suggestions);
        
        return sidebar;
    }
    
    /**
     * Create friend request box - مع صورة افتراضية
     */
    private VBox createFriendRequestBox(User requester) {
        VBox box = new VBox(5);
        box.setStyle("-fx-padding: 10px; -fx-background-color: #f8f9fa; -fx-background-radius: 5px;");
        
        HBox userInfo = new HBox(10);
        userInfo.setAlignment(Pos.CENTER_LEFT);
        
        // صورة المستخدم (حقيقية أو افتراضية)
        Node profileNode;
        
        if (requester.getProfilePicture() != null && !requester.getProfilePicture().isEmpty()) {
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(30);
            profilePic.setFitHeight(30);
            profilePic.setStyle("-fx-background-radius: 15px; -fx-border-radius: 15px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, requester.getProfilePicture());
            profileNode = profilePic;
        } else {
            String firstLetter = requester.getName().substring(0, 1).toUpperCase();
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 30px;" +
                "-fx-min-height: 30px;" +
                "-fx-max-width: 30px;" +
                "-fx-max-height: 30px;" +
                "-fx-background-radius: 15px;" +
                "-fx-alignment: center;"
            );
            profileNode = avatarLabel;
        }
        
        Label nameLabel = new Label(requester.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
        
        userInfo.getChildren().addAll(profileNode, nameLabel);
        
        HBox buttons = new HBox(5);
        
        Button acceptBtn = new Button("✓ Accept");
        acceptBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 5px 10px;" +
            "-fx-background-radius: 3px;" +
            "-fx-cursor: hand;"
        );
        
        Button rejectBtn = new Button("✗ Reject");
        rejectBtn.setStyle(
            "-fx-background-color: #dc3545;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 5px 10px;" +
            "-fx-background-radius: 3px;" +
            "-fx-cursor: hand;"
        );
        
        acceptBtn.setOnAction(e -> {
            if (friendController.acceptFriendRequest(currentUser.getId(), requester.getId())) {
                AlertUtils.showSuccess("Success", "Friend request accepted!");
                refreshRightSidebar();
            }
        });
        
        rejectBtn.setOnAction(e -> {
            if (friendController.rejectFriendRequest(currentUser.getId(), requester.getId())) {
                AlertUtils.showInfo("Request Rejected", "Friend request rejected");
                refreshRightSidebar();
            }
        });
        
        buttons.getChildren().addAll(acceptBtn, rejectBtn);
        box.getChildren().addAll(userInfo, buttons);
        
        return box;
    }
    
    /**
     * Create suggestion box - مع صورة افتراضية
     */
    private HBox createSuggestionBox(User user) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-padding: 5px 0;");
        
        // صورة المستخدم (حقيقية أو افتراضية)
        Node profileNode;
        
        if (user.getProfilePicture() != null && !user.getProfilePicture().isEmpty()) {
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(30);
            profilePic.setFitHeight(30);
            profilePic.setStyle("-fx-background-radius: 15px; -fx-border-radius: 15px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, user.getProfilePicture());
            profileNode = profilePic;
        } else {
            String firstLetter = user.getName().substring(0, 1).toUpperCase();
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 30px;" +
                "-fx-min-height: 30px;" +
                "-fx-max-width: 30px;" +
                "-fx-max-height: 30px;" +
                "-fx-background-radius: 15px;" +
                "-fx-alignment: center;"
            );
            profileNode = avatarLabel;
        }
        
        VBox userInfo = new VBox(2);
        Label nameLabel = new Label(user.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #333;");
        
        Label mutualLabel = new Label("Add friend");
        mutualLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 10px;");
        
        userInfo.getChildren().addAll(nameLabel, mutualLabel);
        
        Button addBtn = new Button("+ Add");
        addBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 10px;" +
            "-fx-padding: 3px 8px;" +
            "-fx-background-radius: 3px;" +
            "-fx-cursor: hand;"
        );
        
        addBtn.setOnAction(e -> {
            if (friendController.sendFriendRequest(currentUser.getId(), user.getId())) {
                AlertUtils.showSuccess("Success", "Friend request sent!");
                addBtn.setDisable(true);
                addBtn.setText("Sent");
            }
        });
        
        HBox.setHgrow(userInfo, Priority.ALWAYS);
        box.getChildren().addAll(profileNode, userInfo, addBtn);
        
        return box;
    }
    
    /**
     * Load news feed
     */
    private void loadNewsFeed() {
        currentPage = 0;
        newsFeedContainer.getChildren().clear();
        
        List<Post> posts = postController.getNewsFeed(currentUser.getId(), POSTS_PER_PAGE, currentPage * POSTS_PER_PAGE);
        
        if (posts.isEmpty()) {
            VBox emptyBox = new VBox(20);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setStyle("-fx-padding: 50px;");
            
            Label emptyLabel = new Label("No posts to show");
            emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #666;");
            
            Button findFriendsBtn = new Button("Find Friends");
            findFriendsBtn.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 10px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;"
            );
            
            findFriendsBtn.setOnAction(e -> openFindFriends());
            
            emptyBox.getChildren().addAll(emptyLabel, findFriendsBtn);
            newsFeedContainer.getChildren().add(emptyBox);
        } else {
            for (Post post : posts) {
                Post fullPost = postController.getPostById(post.getId());
                if (fullPost != null) {
                    VBox postBox = createPostBox(fullPost);
                    newsFeedContainer.getChildren().add(postBox);
                } else {
                    VBox postBox = createPostBox(post);
                    newsFeedContainer.getChildren().add(postBox);
                }
            }
        }
    }
    
    /**
     * Load more posts
     */
    private void loadMorePosts() {
        currentPage++;
        List<Post> posts = postController.getNewsFeed(currentUser.getId(), POSTS_PER_PAGE, currentPage * POSTS_PER_PAGE);
        
        for (Post post : posts) {
            VBox postBox = createPostBox(post);
            newsFeedContainer.getChildren().add(postBox);
        }
    }
    
    /**
     * Create post box - مع صورة افتراضية للمستخدم
     */
    private VBox createPostBox(Post post) {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        
        // Post header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        // صورة المستخدم (حقيقية أو افتراضية)
        Node profileNode;
        
        if (post.getUser() != null && post.getUser().getProfilePicture() != null 
                && !post.getUser().getProfilePicture().isEmpty()) {
            // صورة حقيقية
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(40);
            profilePic.setFitHeight(40);
            profilePic.setStyle("-fx-background-radius: 20px; -fx-border-radius: 20px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, post.getUser().getProfilePicture());
            profileNode = profilePic;
        } else {
            // صورة افتراضية - حرف أول من الاسم
            String firstLetter = post.getUser() != null ? 
                post.getUser().getName().substring(0, 1).toUpperCase() : "U";
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 40px;" +
                "-fx-min-height: 40px;" +
                "-fx-max-width: 40px;" +
                "-fx-max-height: 40px;" +
                "-fx-background-radius: 20px;" +
                "-fx-alignment: center;"
            );
            profileNode = avatarLabel;
        }
        
        VBox userInfo = new VBox(2);
        Label nameLabel = new Label(post.getUser() != null ? post.getUser().getName() : "Unknown User");
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");
        
        // Time with icon
        HBox timeBox = new HBox(5);
        timeBox.setAlignment(Pos.CENTER_LEFT);
        
        Label clockIcon = new Label("🕒");
        clockIcon.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        
        Label timeLabel = new Label(DateUtils.getRelativeTime(post.getCreatedAt()));
        timeLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        
        timeBox.getChildren().addAll(clockIcon, timeLabel);
        
        userInfo.getChildren().addAll(nameLabel, timeBox);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Post actions menu (for post owner only)
        HBox postActions = new HBox(10);
        postActions.setAlignment(Pos.CENTER_RIGHT);
        
        // Only show edit/delete if current user is the post owner
        if (post.getUserId() == currentUser.getId()) {
            Button editPostBtn = new Button("Edit");
            editPostBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #4267B2;" +
                "-fx-font-size: 13px;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 5px 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #4267B2;" +
                "-fx-border-radius: 15px;" +
                "-fx-border-width: 1px;"
            );
            editPostBtn.setTooltip(new Tooltip("Edit post"));
            editPostBtn.setOnAction(e -> showEditPostDialog(post));
            
            // Hover effect for edit button
            editPostBtn.setOnMouseEntered(e -> 
                editPostBtn.setStyle(
                    "-fx-background-color: #4267B2;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 13px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 5px 10px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-border-color: #4267B2;" +
                    "-fx-border-radius: 15px;" +
                    "-fx-border-width: 1px;"
                )
            );
            editPostBtn.setOnMouseExited(e -> 
                editPostBtn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #4267B2;" +
                    "-fx-font-size: 13px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 5px 10px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-border-color: #4267B2;" +
                    "-fx-border-radius: 15px;" +
                    "-fx-border-width: 1px;"
                )
            );
            
            Button deletePostBtn = new Button("Delete");
            deletePostBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #dc3545;" +
                "-fx-font-size: 13px;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 5px 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #dc3545;" +
                "-fx-border-radius: 15px;" +
                "-fx-border-width: 1px;"
            );
            deletePostBtn.setTooltip(new Tooltip("Delete post"));
            deletePostBtn.setOnAction(e -> deletePost(post));
            
            // Hover effect for delete button
            deletePostBtn.setOnMouseEntered(e -> 
                deletePostBtn.setStyle(
                    "-fx-background-color: #dc3545;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 13px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 5px 10px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-border-color: #dc3545;" +
                    "-fx-border-radius: 15px;" +
                    "-fx-border-width: 1px;"
                )
            );
            deletePostBtn.setOnMouseExited(e -> 
                deletePostBtn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #dc3545;" +
                    "-fx-font-size: 13px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 5px 10px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-border-color: #dc3545;" +
                    "-fx-border-radius: 15px;" +
                    "-fx-border-width: 1px;"
                )
            );
            
            postActions.getChildren().addAll(editPostBtn, deletePostBtn);
        }
        
        Label privacyLabel = new Label(getPrivacyIcon(post.getPrivacy()));
        privacyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
        
        header.getChildren().addAll(profileNode, userInfo, spacer, postActions, privacyLabel);
        
        // Post content
        Label contentLabel = new Label(post.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10px 0; -fx-text-fill: #333;");
        
        // Post image
        ImageView postImage = null;
        if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
            postImage = new ImageView();
            postImage.setFitWidth(500);
            postImage.setPreserveRatio(true);
            ImageUtils.setImage(postImage, post.getImagePath());
            postImage.setStyle("-fx-border-color: #e0e0e0; -fx-border-width: 1px; -fx-border-radius: 5px;");
        }
        
        // Post stats
        HBox stats = new HBox(20);
        stats.setStyle("-fx-padding: 10px 0; -fx-border-color: #e0e0e0; -fx-border-width: 1px 0;");
        
        Label likesLabel = new Label("❤ " + post.getLikesCount() + " likes");
        likesLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        
        Label commentsLabel = new Label("💬 " + post.getCommentsCount() + " comments");
        commentsLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        
        stats.getChildren().addAll(likesLabel, commentsLabel);
        
        // Post actions
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER);
        
        boolean[] userLiked = {postController.hasUserLiked(currentUser.getId(), post.getId())};
        
        Button likeBtn = new Button(userLiked[0] ? "❤ Liked" : "🤍 Like");
        likeBtn.setStyle(getButtonStyle(userLiked[0]));
        likeBtn.setPrefWidth(120);
        likeBtn.setPrefHeight(35);
        
        Button commentBtn = new Button("💬 Comment");
        commentBtn.setStyle(getButtonStyle(false));
        commentBtn.setPrefWidth(120);
        commentBtn.setPrefHeight(35);
        
        Button shareBtn = new Button("↗️ Share");
        shareBtn.setStyle(getButtonStyle(false));
        shareBtn.setPrefWidth(120);
        shareBtn.setPrefHeight(35);
        
        likeBtn.setOnAction(e -> {
            if (userLiked[0]) {
                if (postController.unlikePost(currentUser.getId(), post.getId())) {
                    post.setLikesCount(post.getLikesCount() - 1);
                    likesLabel.setText("❤" + post.getLikesCount() + " likes");
                    likeBtn.setText("🤍 Like");
                    likeBtn.setStyle(getButtonStyle(false));
                    userLiked[0] = false;
                }
            } else {
                if (postController.likePost(currentUser.getId(), post.getId())) {
                    post.setLikesCount(post.getLikesCount() + 1);
                    likesLabel.setText("❤ " + post.getLikesCount() + " likes");
                    likeBtn.setText("❤ Liked");
                    likeBtn.setStyle(getButtonStyle(true));
                    userLiked[0] = true;
                }
            }
        });
        
        // Comment button action
        commentBtn.setOnAction(e -> showCommentDialog(post));
        
        // Share button action
        shareBtn.setOnAction(e -> showShareDialog(post));
        
        actions.getChildren().addAll(likeBtn, commentBtn, shareBtn);
        
        // Comments section
        VBox commentsSection = createCommentsSection(post);
        
        box.getChildren().add(header);
        box.getChildren().add(contentLabel);
        if (postImage != null) {
            box.getChildren().add(postImage);
        }
        box.getChildren().add(stats);
        box.getChildren().add(actions);
        if (commentsSection != null) {
            box.getChildren().add(commentsSection);
        }
        
        return box;
    }
    
    /**
     * Show share dialog
     */
    private void showShareDialog(Post post) {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Share Post");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(400);
        
        Label titleLabel = new Label("Share Post");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        Label contentLabel = new Label(post.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10px; -fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-text-fill: #333;");
        contentLabel.setMaxWidth(350);
        
        Label optionsLabel = new Label("Share to:");
        optionsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333; -fx-padding: 10px 0 0 0;");
        
        // Share options
        HBox shareOptions = new HBox(20);
        shareOptions.setAlignment(Pos.CENTER);
        shareOptions.setPadding(new Insets(10, 0, 20, 0));
        
        // Timeline option
        VBox timelineBox = createShareOption("📱", "Timeline");
        timelineBox.setOnMouseClicked(e -> shareToTimeline(post, dialogStage));
        
        // Friend option
        VBox friendBox = createShareOption("👥", "Friend");
        friendBox.setOnMouseClicked(e -> shareToFriend(post, dialogStage));
        
        // Copy link option
        VBox copyBox = createShareOption("🔗", "Copy Link");
        copyBox.setOnMouseClicked(e -> copyPostLink(post, dialogStage));
        
        shareOptions.getChildren().addAll(timelineBox, friendBox, copyBox);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(
            "-fx-background-color: #6c757d;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 8px 20px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        cancelBtn.setOnAction(e -> dialogStage.close());
        
        layout.getChildren().addAll(titleLabel, contentLabel, optionsLabel, shareOptions, cancelBtn);
        
        Scene scene = new Scene(layout);
        dialogStage.setScene(scene);
        dialogStage.show();
    }
    
    /**
     * Create share option box
     */
    private VBox createShareOption(String icon, String text) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setStyle(
            "-fx-background-color: #f0f2f5;" +
            "-fx-padding: 15px;" +
            "-fx-background-radius: 10px;" +
            "-fx-min-width: 80px;" +
            "-fx-cursor: hand;"
        );
        
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 24px;");
        
        Label textLabel = new Label(text);
        textLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #333;");
        
        box.getChildren().addAll(iconLabel, textLabel);
        
        // Hover effect
        box.setOnMouseEntered(e -> 
            box.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-padding: 15px;" +
                "-fx-background-radius: 10px;" +
                "-fx-min-width: 80px;" +
                "-fx-cursor: hand;"
            )
        );
        box.setOnMouseExited(e -> 
            box.setStyle(
                "-fx-background-color: #f0f2f5;" +
                "-fx-padding: 15px;" +
                "-fx-background-radius: 10px;" +
                "-fx-min-width: 80px;" +
                "-fx-cursor: hand;"
            )
        );
        
        return box;
    }
    
    /**
     * Share to timeline
     */
    private void shareToTimeline(Post originalPost, Stage dialogStage) {
        dialogStage.close();
        
        // Create a new post with reference to original
        Stage shareDialog = new Stage();
        shareDialog.initModality(Modality.APPLICATION_MODAL);
        shareDialog.setTitle("Share to Timeline");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(500);
        
        Label titleLabel = new Label("Share to Timeline");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        Label sharedContentLabel = new Label("Sharing: " + originalPost.getContent());
        sharedContentLabel.setWrapText(true);
        sharedContentLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10px; -fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-text-fill: #333;");
        
        TextArea commentArea = new TextArea();
        commentArea.setPromptText("Add a comment (optional)");
        commentArea.setPrefRowCount(3);
        commentArea.setWrapText(true);
        commentArea.setStyle("-fx-text-fill: #333; -fx-prompt-text-fill: #999;");
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        Button shareBtn = new Button("Share");
        shareBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        buttonBox.getChildren().addAll(cancelBtn, shareBtn);
        
        layout.getChildren().addAll(titleLabel, sharedContentLabel, commentArea, buttonBox);
        
        Scene scene = new Scene(layout);
        shareDialog.setScene(scene);
        
        cancelBtn.setOnAction(e -> shareDialog.close());
        
        shareBtn.setOnAction(e -> {
            // Create a new post as a share
            Post sharedPost = new Post();
            sharedPost.setUserId(currentUser.getId());
            
            String shareText = "Shared a post";
            if (!commentArea.getText().trim().isEmpty()) {
                shareText = commentArea.getText().trim() + "\n\n[Shared post] " + originalPost.getContent();
            } else {
                shareText = "[Shared post] " + originalPost.getContent();
            }
            
            sharedPost.setContent(shareText);
            sharedPost.setPrivacy("public");
            
            if (postController.createPost(sharedPost)) {
                AlertUtils.showSuccess("Success", "Post shared successfully!");
                shareDialog.close();
                loadNewsFeed();
            } else {
                AlertUtils.showError("Error", "Failed to share post");
            }
        });
        
        shareDialog.show();
    }
    
    /**
     * Share to friend (open friend selector)
     */
    private void shareToFriend(Post originalPost, Stage dialogStage) {
        dialogStage.close();
        
        // Get friends list
        List<User> friends = friendController.getFriendsList(currentUser.getId());
        
        if (friends.isEmpty()) {
            AlertUtils.showInfo("No Friends", "You don't have any friends to share with.");
            return;
        }
        
        Stage friendStage = new Stage();
        friendStage.initModality(Modality.APPLICATION_MODAL);
        friendStage.setTitle("Share with Friend");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(400);
        layout.setPrefHeight(500);
        
        Label titleLabel = new Label("Select a friend to share with");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        TextField searchField = new TextField();
        searchField.setPromptText("Search friends...");
        searchField.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 20px; -fx-padding: 8px 15px; -fx-text-fill: #333;");
        
        VBox friendsList = new VBox(10);
        friendsList.setStyle("-fx-padding: 10px;");
        
        ScrollPane scrollPane = new ScrollPane(friendsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        // Load friends
        for (User friend : friends) {
            HBox friendItem = createFriendShareItem(friend, originalPost, friendStage);
            friendsList.getChildren().add(friendItem);
        }
        
        // Search functionality
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            friendsList.getChildren().clear();
            String query = newVal.toLowerCase();
            
            for (User friend : friends) {
                if (friend.getName().toLowerCase().contains(query)) {
                    HBox friendItem = createFriendShareItem(friend, originalPost, friendStage);
                    friendsList.getChildren().add(friendItem);
                }
            }
            
            if (friendsList.getChildren().isEmpty()) {
                Label noResults = new Label("No friends found");
                noResults.setStyle("-fx-text-fill: #666; -fx-padding: 20px;");
                friendsList.getChildren().add(noResults);
            }
        });
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> friendStage.close());
        
        layout.getChildren().addAll(titleLabel, searchField, scrollPane, cancelBtn);
        
        Scene scene = new Scene(layout);
        friendStage.setScene(scene);
        friendStage.show();
    }
    
    /**
     * Create friend item for sharing - مع صورة افتراضية
     */
    private HBox createFriendShareItem(User friend, Post originalPost, Stage stage) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-padding: 10px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        // Profile picture
        Node profileNode;
        if (friend.getProfilePicture() != null && !friend.getProfilePicture().isEmpty()) {
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(40);
            profilePic.setFitHeight(40);
            profilePic.setStyle("-fx-background-radius: 20px; -fx-border-radius: 20px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, friend.getProfilePicture());
            profileNode = profilePic;
        } else {
            String firstLetter = friend.getName().substring(0, 1).toUpperCase();
            Label avatar = new Label(firstLetter);
            avatar.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 40px;" +
                "-fx-min-height: 40px;" +
                "-fx-background-radius: 20px;" +
                "-fx-alignment: center;"
            );
            profileNode = avatar;
        }
        
        Label nameLabel = new Label(friend.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button sendBtn = new Button("Send");
        sendBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 3px 10px;" +
            "-fx-background-radius: 3px;" +
            "-fx-cursor: hand;"
        );
        
        box.getChildren().addAll(profileNode, nameLabel, spacer, sendBtn);
        
        sendBtn.setOnAction(e -> {
            // Create a private post or send as message
            AlertUtils.showSuccess("Success", "Post shared with " + friend.getName());
            stage.close();
        });
        
        return box;
    }
    
    /**
     * Copy post link
     */
    private void copyPostLink(Post post, Stage dialogStage) {
        dialogStage.close();
        
        // Create a fake link
        String postLink = "https://socialapp.com/post/" + post.getId();
        
        // Copy to clipboard
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putString(postLink);
        clipboard.setContent(content);
        
        AlertUtils.showSuccess("Link Copied", "Post link copied to clipboard:\n" + postLink);
    }
    
    /**
     * Create comments section for a post
     */
    private VBox createCommentsSection(Post post) {
        if (post.getCommentsCount() == 0) {
            return null;
        }
        
        VBox commentsSection = new VBox(10);
        commentsSection.setStyle("-fx-padding: 10px 0 0 0;");
        
        List<Comment> comments = postController.getCommentsForPost(post.getId());
        
        if (comments.isEmpty()) {
            return null;
        }
        
        int showCount = Math.min(2, comments.size());
        for (int i = 0; i < showCount; i++) {
            HBox commentBox = createCommentBox(comments.get(i), post);
            commentsSection.getChildren().add(commentBox);
        }
        
        if (comments.size() > 2) {
            Label moreComments = new Label("View all " + comments.size() + " comments");
            moreComments.setStyle("-fx-text-fill: #4267B2; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 5px 0; -fx-font-weight: bold;");
            moreComments.setOnMouseClicked(e -> showAllComments(post));
            commentsSection.getChildren().add(moreComments);
        }
        
        return commentsSection;
    }
    
    /**
     * Create comment box - مع صورة ظاهرة
     */
    private HBox createCommentBox(Comment comment, Post post) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.TOP_LEFT);
        box.setStyle("-fx-padding: 5px 0;");
        
        // صورة المستخدم
        Node profileNode;
        
        if (comment.getUser() != null && comment.getUser().getProfilePicture() != null 
                && !comment.getUser().getProfilePicture().isEmpty()) {
            // إذا كان في صورة حقيقية
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(30);
            profilePic.setFitHeight(30);
            profilePic.setStyle("-fx-background-radius: 15px; -fx-border-radius: 15px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, comment.getUser().getProfilePicture());
            profileNode = profilePic;
        } else {
            // صورة افتراضية - حرف أول من الاسم
            String firstLetter = comment.getUser() != null ? 
                comment.getUser().getName().substring(0, 1).toUpperCase() : "U";
            
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 30px;" +
                "-fx-min-height: 30px;" +
                "-fx-max-width: 30px;" +
                "-fx-max-height: 30px;" +
                "-fx-background-radius: 15px;" +
                "-fx-alignment: center;"
            );
            profileNode = avatarLabel;
        }
        
        // محتوى التعليق
        VBox content = new VBox(2);
        content.setStyle("-fx-background-color: #f0f2f5; -fx-padding: 8px 12px; -fx-background-radius: 18px; -fx-max-width: 400;");
        
        HBox commentHeader = new HBox(10);
        commentHeader.setAlignment(Pos.CENTER_LEFT);
        
        // اسم المستخدم
        Label nameLabel = new Label(comment.getUser() != null ? comment.getUser().getName() : "Unknown");
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #333;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Comment actions (for comment owner only)
        HBox commentActions = new HBox(5);
        commentActions.setAlignment(Pos.CENTER_RIGHT);
        
        // Only show edit/delete if current user is the comment owner
        if (comment.getUserId() == currentUser.getId()) {
            Button editCommentBtn = new Button("Edit");
            editCommentBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #4267B2;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 3px 8px;" +
                "-fx-font-weight: bold;"
            );
            editCommentBtn.setTooltip(new Tooltip("Edit comment"));
            editCommentBtn.setOnAction(e -> showEditCommentDialog(comment, post));
            
            // Hover effect
            editCommentBtn.setOnMouseEntered(e -> 
                editCommentBtn.setStyle(
                    "-fx-background-color: #4267B2;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 11px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 3px 8px;" +
                    "-fx-font-weight: bold;"
                )
            );
            editCommentBtn.setOnMouseExited(e -> 
                editCommentBtn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #4267B2;" +
                    "-fx-font-size: 11px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 3px 8px;" +
                    "-fx-font-weight: bold;"
                )
            );
            
            Button deleteCommentBtn = new Button("Delete");
            deleteCommentBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #dc3545;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 3px 8px;" +
                "-fx-font-weight: bold;"
            );
            deleteCommentBtn.setTooltip(new Tooltip("Delete comment"));
            deleteCommentBtn.setOnAction(e -> deleteComment(comment, post));
            
            // Hover effect
            deleteCommentBtn.setOnMouseEntered(e -> 
                deleteCommentBtn.setStyle(
                    "-fx-background-color: #dc3545;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 11px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 3px 8px;" +
                    "-fx-font-weight: bold;"
                )
            );
            deleteCommentBtn.setOnMouseExited(e -> 
                deleteCommentBtn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #dc3545;" +
                    "-fx-font-size: 11px;" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 3px 8px;" +
                    "-fx-font-weight: bold;"
                )
            );
            
            commentActions.getChildren().addAll(editCommentBtn, deleteCommentBtn);
        }
        
        commentHeader.getChildren().addAll(nameLabel, spacer, commentActions);
        
        // نص التعليق
        Label commentLabel = new Label(comment.getContent());
        commentLabel.setWrapText(true);
        commentLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #333;");
        
        content.getChildren().addAll(commentHeader, commentLabel);
        
        box.getChildren().addAll(profileNode, content);
        
        return box;
    }
    
    /**
     * Show edit post dialog
     */
    private void showEditPostDialog(Post post) {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Edit Post");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(500);
        
        Label titleLabel = new Label("Edit Post");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        HBox privacyBox = new HBox(10);
        privacyBox.setAlignment(Pos.CENTER_LEFT);
        
        Label privacyLabel = new Label("Privacy:");
        privacyLabel.setStyle("-fx-text-fill: #333;");
        
        ComboBox<String> privacyCombo = new ComboBox<>();
        privacyCombo.getItems().addAll("Public", "Friends Only", "Private");
        
        switch (post.getPrivacy()) {
            case "public":
                privacyCombo.setValue("Public");
                break;
            case "friends":
                privacyCombo.setValue("Friends Only");
                break;
            case "private":
                privacyCombo.setValue("Private");
                break;
        }
        privacyCombo.setStyle("-fx-text-fill: #333;");
        
        privacyBox.getChildren().addAll(privacyLabel, privacyCombo);
        
        TextArea contentArea = new TextArea(post.getContent());
        contentArea.setPromptText("What's on your mind?");
        contentArea.setPrefRowCount(5);
        contentArea.setWrapText(true);
        contentArea.setStyle("-fx-text-fill: #333; -fx-prompt-text-fill: #999;");
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        buttonBox.getChildren().addAll(cancelBtn, saveBtn);
        
        layout.getChildren().addAll(titleLabel, privacyBox, contentArea, buttonBox);
        
        Scene scene = new Scene(layout);
        dialogStage.setScene(scene);
        
        cancelBtn.setOnAction(e -> dialogStage.close());
        
        saveBtn.setOnAction(e -> {
            if (contentArea.getText().trim().isEmpty()) {
                AlertUtils.showWarning("Warning", "Please enter post content");
                return;
            }
            
            post.setContent(contentArea.getText().trim());
            
            String privacy = privacyCombo.getValue();
            switch (privacy) {
                case "Public":
                    post.setPrivacy("public");
                    break;
                case "Friends Only":
                    post.setPrivacy("friends");
                    break;
                case "Private":
                    post.setPrivacy("private");
                    break;
            }
            
            if (postController.updatePost(post)) {
                AlertUtils.showSuccess("Success", "Post updated successfully!");
                dialogStage.close();
                loadNewsFeed();
            } else {
                AlertUtils.showError("Error", "Failed to update post");
            }
        });
        
        dialogStage.showAndWait();
    }
    
    /**
     * Delete post
     */
    private void deletePost(Post post) {
        boolean confirm = AlertUtils.showConfirmation("Delete Post", 
            "Are you sure you want to delete this post? This action cannot be undone.");
        
        if (confirm) {
            if (postController.deletePost(post.getId(), currentUser.getId())) {
                AlertUtils.showSuccess("Success", "Post deleted successfully!");
                loadNewsFeed();
            } else {
                AlertUtils.showError("Error", "Failed to delete post");
            }
        }
    }
    
    /**
     * Show edit comment dialog
     */
    private void showEditCommentDialog(Comment comment, Post post) {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Edit Comment");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(400);
        
        Label titleLabel = new Label("Edit Comment");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        TextArea contentArea = new TextArea(comment.getContent());
        contentArea.setPromptText("Edit your comment...");
        contentArea.setPrefRowCount(3);
        contentArea.setWrapText(true);
        contentArea.setStyle("-fx-text-fill: #333; -fx-prompt-text-fill: #999;");
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        buttonBox.getChildren().addAll(cancelBtn, saveBtn);
        
        layout.getChildren().addAll(titleLabel, contentArea, buttonBox);
        
        Scene scene = new Scene(layout);
        dialogStage.setScene(scene);
        
        cancelBtn.setOnAction(e -> dialogStage.close());
        
        saveBtn.setOnAction(e -> {
            if (contentArea.getText().trim().isEmpty()) {
                AlertUtils.showWarning("Warning", "Please enter comment content");
                return;
            }
            
            comment.setContent(contentArea.getText().trim());
            
            boolean updated = postController.updateComment(comment);
            
            if (updated) {
                AlertUtils.showSuccess("Success", "Comment updated successfully!");
                dialogStage.close();
                loadNewsFeed();
                refreshPostInFeed(post);
            } else {
                AlertUtils.showError("Error", "Failed to update comment");
            }
        });
        
        dialogStage.showAndWait();
    }
    
    /**
     * Delete comment
     */
    private void deleteComment(Comment comment, Post post) {
        boolean confirm = AlertUtils.showConfirmation("Delete Comment", 
            "Are you sure you want to delete this comment?");
        
        if (confirm) {
            if (postController.deleteComment(comment.getId(), currentUser.getId())) {
                AlertUtils.showSuccess("Success", "Comment deleted successfully!");
                loadNewsFeed();
            } else {
                AlertUtils.showError("Error", "Failed to delete comment");
            }
        }
    }
    
    /**
     * Get button style
     */
    private String getButtonStyle(boolean active) {
        if (active) {
            return "-fx-background-color: #4267B2; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;";
        } else {
            return "-fx-background-color: #f0f2f5; -fx-text-fill: #333; -fx-font-size: 13px; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;";
        }
    }
    
    /**
     * Get privacy icon
     */
    private String getPrivacyIcon(String privacy) {
        switch (privacy) {
            case "public":
                return "🌎 Public";
            case "friends":
                return "👥 Friends";
            case "private":
                return "🔒 Only me";
            default:
                return "🌎 Public";
        }
    }
    
    /**
     * Show create post dialog (original)
     */
  
    
    
    /**
 * Show create post dialog - مع استخدام الإعداد الافتراضي
 */
private void showCreatePostDialog() {
    // جلب الإعداد الافتراضي للخصوصية
    PrivacyController privacyController = new PrivacyController();
    String defaultPrivacy = privacyController.getDefaultPostPrivacy(currentUser.getId());
    
    Stage dialogStage = new Stage();
    dialogStage.initModality(Modality.APPLICATION_MODAL);
    dialogStage.setTitle("Create Post");
    
    VBox layout = new VBox(20);
    layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
    layout.setPrefWidth(500);
    
    Label titleLabel = new Label("Create New Post");
    titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
    
    // Privacy selector
    HBox privacyBox = new HBox(10);
    privacyBox.setAlignment(Pos.CENTER_LEFT);
    
    Label privacyLabel = new Label("Privacy:");
    privacyLabel.setStyle("-fx-text-fill: #333;");
    
    ComboBox<String> privacyCombo = new ComboBox<>();
    privacyCombo.getItems().addAll("Public", "Friends Only", "Private");
    
    // Set default value based on user settings
    switch (defaultPrivacy) {
        case "public":
            privacyCombo.setValue("Public");
            break;
        case "friends":
            privacyCombo.setValue("Friends Only");
            break;
        case "private":
            privacyCombo.setValue("Private");
            break;
        default:
            privacyCombo.setValue("Public");
            break;
    }
    
    privacyCombo.setStyle("-fx-text-fill: #333;");
    
    privacyBox.getChildren().addAll(privacyLabel, privacyCombo);
    
    TextArea contentArea = new TextArea();
    contentArea.setPromptText("What's on your mind?");
    contentArea.setPrefRowCount(5);
    contentArea.setWrapText(true);
    contentArea.setStyle("-fx-text-fill: #333; -fx-prompt-text-fill: #999;");
    
    // Image selection section
    VBox imageSection = new VBox(10);
    imageSection.setStyle("-fx-padding: 10px; -fx-background-color: #f8f9fa; -fx-background-radius: 5px;");
    
    HBox imageSelectBox = new HBox(10);
    imageSelectBox.setAlignment(Pos.CENTER_LEFT);
    
    Button chooseImageBtn = new Button("Choose Image");
    chooseImageBtn.setStyle(
        "-fx-background-color: #4267B2;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 12px;" +
        "-fx-padding: 5px 15px;" +
        "-fx-background-radius: 5px;" +
        "-fx-cursor: hand;"
    );
    
    Label imagePathLabel = new Label("No image selected");
    imagePathLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
    
    imageSelectBox.getChildren().addAll(chooseImageBtn, imagePathLabel);
    
    // Image preview (initially hidden)
    VBox previewBox = new VBox(10);
    previewBox.setVisible(false);
    previewBox.setManaged(false);
    
    ImageView previewImage = new ImageView();
    previewImage.setFitWidth(400);
    previewImage.setPreserveRatio(true);
    
    previewBox.getChildren().add(previewImage);
    
    imageSection.getChildren().addAll(imageSelectBox, previewBox);
    
    // Store selected image path
    final String[] selectedImagePath = {null};
    
    // Choose image action
    chooseImageBtn.setOnAction(e -> {
        File selectedFile = ImageUtils.chooseImage(dialogStage);
        if (selectedFile != null) {
            try {
                String imagePath = ImageUtils.savePostImage(selectedFile, 0);
                if (imagePath != null) {
                    selectedImagePath[0] = imagePath;
                    imagePathLabel.setText(selectedFile.getName());
                    
                    // Show preview
                    ImageUtils.setImage(previewImage, imagePath);
                    previewBox.setVisible(true);
                    previewBox.setManaged(true);
                }
            } catch (Exception ex) {
                AlertUtils.showException("Error", "Failed to process image", ex);
            }
        }
    });
    
    HBox buttonBox = new HBox(10);
    buttonBox.setAlignment(Pos.CENTER_RIGHT);
    
    Button cancelBtn = new Button("Cancel");
    cancelBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
    
    Button postBtn = new Button("Post");
    postBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
    
    buttonBox.getChildren().addAll(cancelBtn, postBtn);
    
    layout.getChildren().addAll(titleLabel, privacyBox, contentArea, imageSection, buttonBox);
    
    Scene scene = new Scene(layout);
    dialogStage.setScene(scene);
    
    cancelBtn.setOnAction(e -> dialogStage.close());
    
    postBtn.setOnAction(e -> {
        if (contentArea.getText().trim().isEmpty()) {
            AlertUtils.showWarning("Warning", "Please enter post content");
            return;
        }
        
        Post post = new Post();
        post.setUserId(currentUser.getId());
        post.setContent(contentArea.getText().trim());
        
        if (selectedImagePath[0] != null) {
            post.setImagePath(selectedImagePath[0]);
        }
        
        String privacy = privacyCombo.getValue();
        switch (privacy) {
            case "Public":
                post.setPrivacy("public");
                break;
            case "Friends Only":
                post.setPrivacy("friends");
                break;
            case "Private":
                post.setPrivacy("private");
                break;
        }
        
        if (postController.createPost(post)) {
            AlertUtils.showSuccess("Success", "Post created successfully!");
            dialogStage.close();
            loadNewsFeed();
        } else {
            AlertUtils.showError("Error", "Failed to create post");
        }
    });
    
    dialogStage.showAndWait();
}


    /**
     * Show comment dialog
     */
    private void showCommentDialog(Post post) {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Comments");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(500);
        layout.setPrefHeight(600);
        
        Label titleLabel = new Label("Comments");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        VBox commentsContainer = new VBox(10);
        commentsContainer.setStyle("-fx-padding: 10px;");
        
        ScrollPane scrollPane = new ScrollPane(commentsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        loadAllCommentsIntoContainer(post, commentsContainer);
        
        HBox addCommentBox = new HBox(10);
        addCommentBox.setAlignment(Pos.CENTER_LEFT);
        addCommentBox.setStyle("-fx-padding: 10px 0 0 0; -fx-border-color: #e0e0e0; -fx-border-width: 1px 0 0 0;");
        
        TextField commentField = new TextField();
        commentField.setPromptText("Write a comment...");
        commentField.setPrefHeight(35);
        commentField.setStyle("-fx-text-fill: #333; -fx-prompt-text-fill: #999; -fx-background-color: #f0f2f5; -fx-background-radius: 20px; -fx-padding: 0 15px;");
        HBox.setHgrow(commentField, Priority.ALWAYS);
        
        Button postCommentBtn = new Button("Post");
        postCommentBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-font-weight: bold;");
        
        postCommentBtn.setOnAction(e -> {
            if (commentField.getText().trim().isEmpty()) {
                AlertUtils.showWarning("Warning", "Please enter a comment");
                return;
            }
            
            Comment newComment = new Comment();
            newComment.setUserId(currentUser.getId());
            newComment.setPostId(post.getId());
            newComment.setContent(commentField.getText().trim());
            
            if (postController.addComment(newComment)) {
                commentField.clear();
                commentsContainer.getChildren().clear();
                loadAllCommentsIntoContainer(post, commentsContainer);
                
                post.setCommentsCount(post.getCommentsCount() + 1);
                refreshPostInFeed(post);
            }
        });
        
        addCommentBox.getChildren().addAll(commentField, postCommentBtn);
        
        layout.getChildren().addAll(titleLabel, scrollPane, addCommentBox);
        
        Scene scene = new Scene(layout);
        dialogStage.setScene(scene);
        dialogStage.show();
    }
    
    /**
     * Load all comments into container (for full comments view)
     */
    private void loadAllCommentsIntoContainer(Post post, VBox container) {
        List<Comment> comments = postController.getCommentsForPost(post.getId());
        
        if (comments.isEmpty()) {
            Label noComments = new Label("No comments yet. Be the first to comment!");
            noComments.setStyle("-fx-text-fill: #666; -fx-font-size: 14px; -fx-padding: 20px; -fx-alignment: center;");
            container.getChildren().add(noComments);
        } else {
            for (Comment comment : comments) {
                HBox commentBox = createCommentBox(comment, post);
                container.getChildren().add(commentBox);
            }
        }
    }
    
    /**
     * Refresh post in feed after adding comment
     */
    private void refreshPostInFeed(Post updatedPost) {
        loadNewsFeed();
    }
    
    /**
     * Show all comments
     */
    private void showAllComments(Post post) {
        showCommentDialog(post);
    }
    
    /**
     * Open privacy settings
     */
    private void openPrivacySettings() {
        PrivacySettingsView privacyView = new PrivacySettingsView(currentUser);
        privacyView.start(new Stage());
    }
    
    /**
     * Open profile
     */
    private void openProfile() {
        ProfileView profileView = new ProfileView(currentUser);
        profileView.start(new Stage());
    }
    
    /**
     * Open friends
     */
    private void openFriends() {
        FriendsView friendsView = new FriendsView(currentUser);
        friendsView.start(new Stage());
    }
    
    /**
     * Open find friends
     */
    private void openFindFriends() {
        FindFriendsView findFriendsView = new FindFriendsView(currentUser);
        findFriendsView.start(new Stage());
    }
    
    /**
     * Perform search
     */
    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            return;
        }
        
        SearchView searchView = new SearchView(currentUser, query);
        searchView.start(new Stage());
    }
    
  
    private void refreshRightSidebar() {
        VBox newSidebar = createRightSidebar();
        ((BorderPane) primaryStage.getScene().getRoot()).setRight(newSidebar);
    }
    

    /**
     * Logout
     */
    private void logout() {
        boolean confirm = AlertUtils.showConfirmation("Logout", "Are you sure you want to logout?");
        if (confirm) {
            primaryStage.close();
            
            LoginView loginView = new LoginView();
            try {
                loginView.start(new Stage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}