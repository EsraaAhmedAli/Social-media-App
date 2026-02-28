
package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import controller.FriendController;
import controller.UserController;
import model.User;
import utils.AlertUtils;
import utils.ImageUtils;

import java.util.List;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.scene.Node;

public class FriendsView {
    
    private Stage stage;
    private User currentUser;
    
    private FriendController friendController;
    private UserController userController;
    
    private VBox friendsContainer;
    private VBox requestsContainer;
    private VBox suggestionsContainer;
    private Label friendsCountLabel;
    
    public FriendsView(User currentUser) {
        this.currentUser = currentUser;
        this.friendController = new FriendController();
        this.userController = new UserController();
    }
    
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Friends");
        stage.setMaximized(true);
        
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f0f2f5;");
        
        // Create header
        VBox header = createHeader();
        mainLayout.setTop(header);
        
        // Create content
        HBox content = createContent();
        mainLayout.setCenter(content);
        
        Scene scene = new Scene(mainLayout, 1000, 700);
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
        Label title = new Label("Friends");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 0 0 0 20px;");
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // User info
        Label welcomeLabel = new Label("Welcome, " + currentUser.getName());
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        
        headerContent.getChildren().addAll(backBtn, logo, title, spacer, welcomeLabel);
        header.getChildren().add(headerContent);
        
        return header;
    }
    
    /**
     * Create content
     */
    private HBox createContent() {
        HBox content = new HBox(20);
        content.setStyle("-fx-padding: 20px;");
        
        // Left sidebar - Friend requests
        VBox leftSidebar = createLeftSidebar();
        leftSidebar.setPrefWidth(300);
        
        // Center - Friends list
        VBox centerContent = createCenterContent();
        centerContent.setPrefWidth(450);
        HBox.setHgrow(centerContent, Priority.ALWAYS);
        
        // Right sidebar - Suggestions
        VBox rightSidebar = createRightSidebar();
        rightSidebar.setPrefWidth(300);
        
        content.getChildren().addAll(leftSidebar, centerContent, rightSidebar);
        
        return content;
    }
    
    /**
     * Create left sidebar (Friend requests)
     */
    private VBox createLeftSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        
        // Title with count
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("Friend Requests");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Label countLabel = new Label();
        countLabel.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 2px 8px;" +
            "-fx-background-radius: 10px;"
        );
        
        titleBox.getChildren().addAll(title, countLabel);
        
        // Requests container
        requestsContainer = new VBox(15);
        
        // Load requests
        loadFriendRequests(countLabel);
        
        // Sent requests link
        Hyperlink sentRequestsLink = new Hyperlink("View Sent Requests");
        sentRequestsLink.setStyle("-fx-text-fill: #4267B2;");
        sentRequestsLink.setOnAction(e -> showSentRequests());
        
        sidebar.getChildren().addAll(titleBox, requestsContainer, sentRequestsLink);
        
        return sidebar;
    }
    
    /**
     * Load friend requests
     */
    private void loadFriendRequests(Label countLabel) {
        requestsContainer.getChildren().clear();
        
        List<User> pendingRequests = friendController.getPendingRequests(currentUser.getId());
        
        // Update count
        countLabel.setText(String.valueOf(pendingRequests.size()));
        
        if (pendingRequests.isEmpty()) {
            Label emptyLabel = new Label("No pending friend requests");
            emptyLabel.setStyle("-fx-text-fill: #999; -fx-padding: 20px 0;");
            requestsContainer.getChildren().add(emptyLabel);
        } else {
            for (User requester : pendingRequests) {
                VBox requestBox = createRequestBox(requester);
                requestsContainer.getChildren().add(requestBox);
            }
        }
    }
    
    /**
     * Create request box - مع صورة ظاهرة
     */
    private VBox createRequestBox(User requester) {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-padding: 15px;" +
            "-fx-background-radius: 8px;"
        );
        
        HBox userInfo = new HBox(10);
        userInfo.setAlignment(Pos.CENTER_LEFT);
        
        // صورة المستخدم (حقيقية أو افتراضية)
        Node profileNode;
        
        if (requester.getProfilePicture() != null && !requester.getProfilePicture().isEmpty()) {
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(50);
            profilePic.setFitHeight(50);
            profilePic.setStyle("-fx-background-radius: 25px; -fx-border-radius: 25px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, requester.getProfilePicture());
            profileNode = profilePic;
        } else {
            String firstLetter = requester.getName().substring(0, 1).toUpperCase();
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 50px;" +
                "-fx-min-height: 50px;" +
                "-fx-max-width: 50px;" +
                "-fx-max-height: 50px;" +
                "-fx-background-radius: 25px;" +
                "-fx-alignment: center;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 1px;"
            );
            profileNode = avatarLabel;
        }
        
        // Name and mutual friends
        VBox nameBox = new VBox(2);
        Label nameLabel = new Label(requester.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");
        
        Label mutualLabel = new Label("2 mutual friends");
        mutualLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        
        nameBox.getChildren().addAll(nameLabel, mutualLabel);
        
        userInfo.getChildren().addAll(profileNode, nameBox);
        
        // Action buttons
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button acceptBtn = new Button("Accept");
        acceptBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5px 15px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        Button rejectBtn = new Button("Reject");
        rejectBtn.setStyle(
            "-fx-background-color: #dc3545;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 5px 15px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        Button profileBtn = new Button("View Profile");
        profileBtn.setStyle(
            "-fx-background-color: #6c757d;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 5px 15px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        acceptBtn.setOnAction(e -> {
            if (friendController.acceptFriendRequest(currentUser.getId(), requester.getId())) {
                AlertUtils.showSuccess("Success", "Friend request accepted!");
                refreshAll();
            }
        });
        
        rejectBtn.setOnAction(e -> {
            if (friendController.rejectFriendRequest(currentUser.getId(), requester.getId())) {
                AlertUtils.showInfo("Request Rejected", "Friend request rejected");
                refreshAll();
            }
        });
        
        profileBtn.setOnAction(e -> {
            ProfileView profileView = new ProfileView(currentUser, requester);
            profileView.start(new Stage());
        });
        
        buttons.getChildren().addAll(acceptBtn, rejectBtn, profileBtn);
        
        box.getChildren().addAll(userInfo, buttons);
        
        return box;
    }
    
    /**
     * Show sent requests
     */
    private void showSentRequests() {
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Sent Friend Requests");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(400);
        layout.setPrefHeight(500);
        
        Label title = new Label("Sent Friend Requests");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        VBox requestsList = new VBox(10);
        
        ScrollPane scrollPane = new ScrollPane(requestsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        List<User> sentRequests = friendController.getSentRequests(currentUser.getId());
        
        if (sentRequests.isEmpty()) {
            Label emptyLabel = new Label("No sent requests");
            emptyLabel.setStyle("-fx-text-fill: #999; -fx-padding: 20px;");
            requestsList.getChildren().add(emptyLabel);
        } else {
            for (User user : sentRequests) {
                HBox requestBox = createSentRequestBox(user);
                requestsList.getChildren().add(requestBox);
            }
        }
        
        Button closeBtn = new Button("Close");
        closeBtn.setStyle(
            "-fx-background-color: #6c757d;" +
            "-fx-text-fill: white;" +
            "-fx-padding: 8px 20px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> dialogStage.close());
        
        layout.getChildren().addAll(title, scrollPane, closeBtn);
        
        Scene scene = new Scene(layout);
        dialogStage.setScene(scene);
        dialogStage.show();
    }
    
    /**
     * Create sent request box - مع صورة ظاهرة
     */
    private HBox createSentRequestBox(User user) {
        HBox box = new HBox(10);
        box.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-padding: 10px;" +
            "-fx-background-radius: 5px;"
        );
        box.setAlignment(Pos.CENTER_LEFT);
        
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
        
        Label nameLabel = new Label(user.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
        HBox.setHgrow(nameLabel, Priority.ALWAYS);
        
        Label pendingLabel = new Label("Pending");
        pendingLabel.setStyle(
            "-fx-background-color: #ffc107;" +
            "-fx-text-fill: #333;" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 2px 8px;" +
            "-fx-background-radius: 10px;"
        );
        
        box.getChildren().addAll(profileNode, nameLabel, pendingLabel);
        
        return box;
    }
    
    /**
     * Create center content (Friends list)
     */
    private VBox createCenterContent() {
        VBox center = new VBox(20);
        center.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        
        // Title with count
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("My Friends");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        friendsCountLabel = new Label();
        friendsCountLabel.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 2px 8px;" +
            "-fx-background-radius: 10px;"
        );
        
        titleBox.getChildren().addAll(title, friendsCountLabel);
        
        // Search box
        HBox searchBox = new HBox(10);
        searchBox.setStyle("-fx-padding: 10px 0;");
        
        TextField searchField = new TextField();
        searchField.setPromptText("Search friends...");
        searchField.setPrefHeight(35);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        
        Button searchBtn = new Button("🔍");
        searchBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-pref-width: 40px;" +
            "-fx-pref-height: 35px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        searchBtn.setOnAction(e -> searchFriends(searchField.getText()));
        
        searchBox.getChildren().addAll(searchField, searchBtn);
        
        // Friends container
        friendsContainer = new VBox(15);
        
        ScrollPane scrollPane = new ScrollPane(friendsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(500);
        
        // Load friends
        loadFriends();
        
        center.getChildren().addAll(titleBox, searchBox, scrollPane);
        
        return center;
    }
    
    /**
     * Load friends list
     */
    private void loadFriends() {
        friendsContainer.getChildren().clear();
        
        List<User> friends = friendController.getFriendsList(currentUser.getId());
        
        // Update count
        friendsCountLabel.setText(String.valueOf(friends.size()));
        
        if (friends.isEmpty()) {
            VBox emptyBox = new VBox(20);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setStyle("-fx-padding: 50px;");
            
            Label emptyLabel = new Label("You don't have any friends yet");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
            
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
            friendsContainer.getChildren().add(emptyBox);
        } else {
            for (User friend : friends) {
                HBox friendBox = createFriendBox(friend);
                friendsContainer.getChildren().add(friendBox);
            }
        }
    }
    
    /**
     * Search friends
     */
    private void searchFriends(String query) {
        if (query.trim().isEmpty()) {
            loadFriends();
            return;
        }
        
        friendsContainer.getChildren().clear();
        
        List<User> allFriends = friendController.getFriendsList(currentUser.getId());
        
        List<User> filteredFriends = allFriends.stream()
            .filter(f -> f.getName().toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
        
        if (filteredFriends.isEmpty()) {
            Label noResults = new Label("No friends found matching '" + query + "'");
            noResults.setStyle("-fx-text-fill: #666; -fx-padding: 20px;");
            friendsContainer.getChildren().add(noResults);
        } else {
            for (User friend : filteredFriends) {
                HBox friendBox = createFriendBox(friend);
                friendsContainer.getChildren().add(friendBox);
            }
        }
    }
    
    /**
     * Create friend box - مع صورة ظاهرة
     */
    private HBox createFriendBox(User friend) {
        HBox box = new HBox(15);
        box.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-padding: 15px;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        );
        box.setAlignment(Pos.CENTER_LEFT);
        
        // صورة المستخدم (حقيقية أو افتراضية)
        Node profileNode;
        
        if (friend.getProfilePicture() != null && !friend.getProfilePicture().isEmpty()) {
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(60);
            profilePic.setFitHeight(60);
            profilePic.setStyle("-fx-background-radius: 30px; -fx-border-radius: 30px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, friend.getProfilePicture());
            profileNode = profilePic;
        } else {
            String firstLetter = friend.getName().substring(0, 1).toUpperCase();
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 60px;" +
                "-fx-min-height: 60px;" +
                "-fx-max-width: 60px;" +
                "-fx-max-height: 60px;" +
                "-fx-background-radius: 30px;" +
                "-fx-alignment: center;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 1px;"
            );
            profileNode = avatarLabel;
        }
        
        // Friend info
        VBox infoBox = new VBox(5);
        
        Label nameLabel = new Label(friend.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #333;");
        
        Label emailLabel = new Label(friend.getEmail());
        emailLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        
        Label mutualLabel = new Label("Mutual friends");
        mutualLabel.setStyle("-fx-text-fill: #4267B2; -fx-font-size: 11px;");
        
        infoBox.getChildren().addAll(nameLabel, emailLabel, mutualLabel);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Actions
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        
        Button messageBtn = new Button("💬");
        messageBtn.setStyle(
            "-fx-background-color: #f0f2f5;" +
            "-fx-font-size: 16px;" +
            "-fx-pref-width: 35px;" +
            "-fx-pref-height: 35px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        Button unfriendBtn = new Button("✕");
        unfriendBtn.setStyle(
            "-fx-background-color: #dc3545;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-pref-width: 35px;" +
            "-fx-pref-height: 35px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        // View profile on click
        box.setOnMouseClicked(e -> {
            ProfileView profileView = new ProfileView(currentUser, friend);
            profileView.start(new Stage());
        });
        
        unfriendBtn.setOnAction(e -> {
            e.consume();
            unfriend(friend);
        });
        
        actions.getChildren().addAll(messageBtn, unfriendBtn);
        
        box.getChildren().addAll(profileNode, infoBox, spacer, actions);
        
        return box;
    }
    
    /**
     * Create right sidebar (Suggestions)
     */
    private VBox createRightSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        
        // Title
        Label title = new Label("People You May Know");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Suggestions container
        suggestionsContainer = new VBox(15);
        
        ScrollPane scrollPane = new ScrollPane(suggestionsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(400);
        
        // Load suggestions
        loadSuggestions();
        
        // Refresh button
        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.setStyle(
            "-fx-background-color: #f0f2f5;" +
            "-fx-text-fill: #333;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 8px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> loadSuggestions());
        
        sidebar.getChildren().addAll(title, scrollPane, refreshBtn);
        
        return sidebar;
    }
    
    /**
     * Load suggestions
     */
    private void loadSuggestions() {
        suggestionsContainer.getChildren().clear();
        
        List<User> suggestions = friendController.getFriendSuggestions(currentUser.getId(), 10);
        
        if (suggestions.isEmpty()) {
            Label emptyLabel = new Label("No suggestions available");
            emptyLabel.setStyle("-fx-text-fill: #999; -fx-padding: 20px;");
            suggestionsContainer.getChildren().add(emptyLabel);
        } else {
            for (User user : suggestions) {
                HBox suggestionBox = createSuggestionBox(user);
                suggestionsContainer.getChildren().add(suggestionBox);
            }
        }
    }
    
    /**
     * Create suggestion box - مع صورة ظاهرة (حقيقية أو افتراضية)
     */
    private HBox createSuggestionBox(User user) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-padding: 5px 0;");
        
        // صورة المستخدم (حقيقية أو افتراضية)
        Node profileNode;
        
        if (user.getProfilePicture() != null && !user.getProfilePicture().isEmpty()) {
            // صورة حقيقية
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(30);
            profilePic.setFitHeight(30);
            profilePic.setStyle("-fx-background-radius: 15px; -fx-border-radius: 15px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, user.getProfilePicture());
            profileNode = profilePic;
        } else {
            // صورة افتراضية - حرف أول من الاسم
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
                "-fx-alignment: center;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 1px;"
            );
            profileNode = avatarLabel;
        }
        
        // User info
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
        
        // View profile on double click
        box.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                ProfileView profileView = new ProfileView(currentUser, user);
                profileView.start(new Stage());
            }
        });
        
        return box;
    }
    
    /**
     * Unfriend
     */
    private void unfriend(User friend) {
        boolean confirm = AlertUtils.showConfirmation("Unfriend", 
            "Are you sure you want to remove " + friend.getName() + " from your friends?");
        
        if (confirm) {
            if (friendController.removeFriend(currentUser.getId(), friend.getId())) {
                AlertUtils.showSuccess("Success", "Friend removed");
                refreshAll();
            } else {
                AlertUtils.showError("Error", "Failed to remove friend");
            }
        }
    }
    
    /**
     * Open Find Friends view
     */
    private void openFindFriends() {
        FindFriendsView findFriendsView = new FindFriendsView(currentUser);
        findFriendsView.start(new Stage());
    }
    
    /**
     * Refresh all content
     */
    private void refreshAll() {
        // Refresh left sidebar
        VBox leftSidebar = createLeftSidebar();
        ((HBox) ((BorderPane) stage.getScene().getRoot()).getCenter()).getChildren().set(0, leftSidebar);
        
        // Refresh center
        loadFriends();
        
        // Refresh right sidebar
        loadSuggestions();
    }
}