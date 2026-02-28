/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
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

public class FindFriendsView {
    
    private Stage stage;
    private User currentUser;
    
    private UserController userController;
    private FriendController friendController;
    
    private VBox resultsContainer;
    private Label resultsCountLabel;
    
    public FindFriendsView(User currentUser) {
        this.currentUser = currentUser;
        this.userController = new UserController();
        this.friendController = new FriendController();
    }
    
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Find Friends");
        stage.setMaximized(true);
        
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f0f2f5;");
        
        // Create header
        VBox header = createHeader();
        mainLayout.setTop(header);
        
        // Create content
        VBox content = createContent();
        mainLayout.setCenter(content);
        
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
        Label title = new Label("Find Friends");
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
    private VBox createContent() {
        VBox content = new VBox(20);
        content.setStyle("-fx-padding: 20px;");
        content.setAlignment(Pos.TOP_CENTER);
        
        // Search box
        VBox searchBox = createSearchBox();
        searchBox.setMaxWidth(600);
        
        // Results container
        VBox resultsBox = createResultsBox();
        resultsBox.setMaxWidth(800);
        
        content.getChildren().addAll(searchBox, resultsBox);
        
        return content;
    }
    
    /**
     * Create search box
     */
    private VBox createSearchBox() {
        VBox box = new VBox(15);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 30px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        box.setAlignment(Pos.CENTER);
        
        Label title = new Label("Search for Friends");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER);
        searchRow.setPrefWidth(500);
        
        TextField searchField = new TextField();
        searchField.setPromptText("Enter name or email...");
        searchField.setPrefHeight(40);
        searchField.setPrefWidth(400);
        searchField.setStyle(
            "-fx-background-color: #f0f2f5;" +
            "-fx-background-radius: 20px;" +
            "-fx-padding: 0 15px;" +
            "-fx-font-size: 14px;"
        );
        
        Button searchBtn = new Button("🔍 Search");
        searchBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10px 25px;" +
            "-fx-background-radius: 20px;" +
            "-fx-cursor: hand;"
        );
        
        searchBtn.setOnAction(e -> performSearch(searchField.getText()));
        
        // Search on Enter key
        searchField.setOnAction(e -> performSearch(searchField.getText()));
        
        searchRow.getChildren().addAll(searchField, searchBtn);
        
        // Suggestions
        HBox suggestionsRow = new HBox(10);
        suggestionsRow.setAlignment(Pos.CENTER);
        suggestionsRow.setStyle("-fx-padding: 20px 0 0 0;");
        
        Label suggestionsLabel = new Label("Suggestions:");
        suggestionsLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #666;");
        
        Button allBtn = createSuggestionChip("All");
        Button mutualBtn = createSuggestionChip("Mutual Friends");
        Button popularBtn = createSuggestionChip("Popular");
        Button nearbyBtn = createSuggestionChip("Nearby");
        
        allBtn.setOnAction(e -> {
            searchField.setText("");
            performSearch("");
        });
        
        suggestionsRow.getChildren().addAll(suggestionsLabel, allBtn, mutualBtn, popularBtn, nearbyBtn);
        
        box.getChildren().addAll(title, searchRow, suggestionsRow);
        
        return box;
    }
    
    /**
     * Create suggestion chip button
     */
    private Button createSuggestionChip(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: #f0f2f5;" +
            "-fx-text-fill: #333;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 5px 15px;" +
            "-fx-background-radius: 20px;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effect
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: #e0e2e5; -fx-text-fill: #333; -fx-font-size: 12px; -fx-padding: 5px 15px; -fx-background-radius: 20px; -fx-cursor: hand;")
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: #f0f2f5; -fx-text-fill: #333; -fx-font-size: 12px; -fx-padding: 5px 15px; -fx-background-radius: 20px; -fx-cursor: hand;")
        );
        
        return btn;
    }
    
    /**
     * Create results box
     */
    private VBox createResultsBox() {
        VBox box = new VBox(15);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        
        // Results header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-padding: 0 0 10px 0; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1px 0;");
        
        Label resultsTitle = new Label("Search Results");
        resultsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        resultsCountLabel = new Label("0 users found");
        resultsCountLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        header.getChildren().addAll(resultsTitle, spacer, resultsCountLabel);
        
        // Results container
        resultsContainer = new VBox(10);
        
        ScrollPane scrollPane = new ScrollPane(resultsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(400);
        
        box.getChildren().addAll(header, scrollPane);
        
        return box;
    }
    
    /**
     * Perform search
     */
    private void performSearch(String query) {
        resultsContainer.getChildren().clear();
        
        List<User> users;
        if (query.trim().isEmpty()) {
            // Show all users except current user
            users = userController.getAllUsers(currentUser.getId());
        } else {
            // Search by name
            users = userController.searchUsers(query);
        }
        
        // Update count
        resultsCountLabel.setText(users.size() + " users found");
        
        if (users.isEmpty()) {
            VBox emptyBox = new VBox(20);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setStyle("-fx-padding: 50px;");
            
            Label emptyLabel = new Label("No users found");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
            
            emptyBox.getChildren().add(emptyLabel);
            resultsContainer.getChildren().add(emptyBox);
        } else {
            for (User user : users) {
                VBox userBox = createUserResultBox(user);
                resultsContainer.getChildren().add(userBox);
            }
        }
    }
    
    /**
     * Create user result box
     */
    private VBox createUserResultBox(User user) {
        VBox box = new VBox(15);
        box.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-padding: 15px;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        );
        
        HBox userInfo = new HBox(15);
        userInfo.setAlignment(Pos.CENTER_LEFT);
        
        // Profile picture
        ImageView profilePic = new ImageView();
        profilePic.setFitWidth(60);
        profilePic.setFitHeight(60);
        profilePic.setStyle("-fx-background-radius: 30px; -fx-border-radius: 30px;");
        
        if (user.getProfilePicture() != null) {
            ImageUtils.setImage(profilePic, user.getProfilePicture());
        }
        
        // User details
        VBox detailsBox = new VBox(5);
        
        Label nameLabel = new Label(user.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        
        Label emailLabel = new Label(user.getEmail());
        emailLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        
        if (user.getBio() != null && !user.getBio().isEmpty()) {
            Label bioLabel = new Label(user.getBio());
            bioLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
            bioLabel.setWrapText(true);
            bioLabel.setMaxWidth(400);
            detailsBox.getChildren().addAll(nameLabel, emailLabel, bioLabel);
        } else {
            detailsBox.getChildren().addAll(nameLabel, emailLabel);
        }
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Action button based on friend status
        Button actionBtn = createActionButton(user);
        
        userInfo.getChildren().addAll(profilePic, detailsBox, spacer, actionBtn);
        
        // Mutual friends (you can calculate actual mutual friends)
        HBox mutualBox = new HBox(5);
        mutualBox.setAlignment(Pos.CENTER_LEFT);
        
        Label mutualLabel = new Label("⭐ Mutual friends"); // Placeholder
        mutualLabel.setStyle("-fx-text-fill: #4267B2; -fx-font-size: 11px;");
        
        mutualBox.getChildren().add(mutualLabel);
        
        box.getChildren().addAll(userInfo, mutualBox);
        
        // View profile on click (except button)
        box.setOnMouseClicked(e -> {
            if (e.getTarget() != actionBtn) {
                ProfileView profileView = new ProfileView(currentUser, user);
                profileView.start(new Stage());
            }
        });
        
        return box;
    }
    
    /**
     * Create action button based on friend status
     */
    private Button createActionButton(User user) {
        Button button = new Button();
        button.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8px 15px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        String status = friendController.getFriendStatus(currentUser.getId(), user.getId());
        
        switch (status) {
            case "accepted":
                button.setText("Friends ✓");
                button.setStyle(
                    "-fx-background-color: #48bb78;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 8px 15px;" +
                    "-fx-background-radius: 5px;" +
                    "-fx-cursor: hand;"
                );
                button.setOnAction(e -> unfriend(user));
                break;
                
            case "pending":
                button.setText("Request Sent");
                button.setDisable(true);
                break;
                
            case "request_received":
                button.setText("Accept Request");
                button.setOnAction(e -> acceptRequest(user));
                break;
                
            default:
                button.setText("Add Friend");
                button.setOnAction(e -> sendRequest(user, button));
                break;
        }
        
        return button;
    }
    
    /**
     * Send friend request
     */
    private void sendRequest(User user, Button button) {
        if (friendController.sendFriendRequest(currentUser.getId(), user.getId())) {
            AlertUtils.showSuccess("Success", "Friend request sent to " + user.getName());
            button.setText("Request Sent");
            button.setDisable(true);
        } else {
            AlertUtils.showError("Error", "Failed to send friend request");
        }
    }
    
    /**
     * Accept friend request
     */
    private void acceptRequest(User user) {
        if (friendController.acceptFriendRequest(currentUser.getId(), user.getId())) {
            AlertUtils.showSuccess("Success", "Friend request accepted!");
            refreshSearch();
        } else {
            AlertUtils.showError("Error", "Failed to accept friend request");
        }
    }
    
    /**
     * Unfriend
     */
    private void unfriend(User user) {
        boolean confirm = AlertUtils.showConfirmation("Unfriend", 
            "Are you sure you want to remove " + user.getName() + " from your friends?");
        
        if (confirm) {
            if (friendController.removeFriend(currentUser.getId(), user.getId())) {
                AlertUtils.showSuccess("Success", "Friend removed");
                refreshSearch();
            } else {
                AlertUtils.showError("Error", "Failed to remove friend");
            }
        }
    }
    
    /**
     * Refresh search results
     */
    private void refreshSearch() {
        // Get the current search query from the search field
        VBox content = (VBox) ((BorderPane) stage.getScene().getRoot()).getCenter();
        VBox searchBox = (VBox) content.getChildren().get(0);
        HBox searchRow = (HBox) searchBox.getChildren().get(1);
        TextField searchField = (TextField) searchRow.getChildren().get(0);
        
        performSearch(searchField.getText());
    }
}