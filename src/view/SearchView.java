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
import controller.PostController;
import controller.UserController;
import model.Post;
import model.User;
import utils.AlertUtils;
import utils.ImageUtils;
import utils.DateUtils;

import java.util.List;
import java.util.ArrayList;  // تمت الإضافة

public class SearchView {
    
    private Stage stage;
    private User currentUser;
    private String searchQuery;
    
    private UserController userController;
    private PostController postController;
    
    private VBox usersContainer;
    private VBox postsContainer;
    private Label resultsSummaryLabel;
    
    public SearchView(User currentUser, String searchQuery) {
        this.currentUser = currentUser;
        this.searchQuery = searchQuery;
        this.userController = new UserController();
        this.postController = new PostController();
    }
    
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Search Results: " + searchQuery);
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
        
        // Perform search
        performSearch();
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
        
        // Search bar
        HBox searchBox = new HBox(5);
        searchBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 20px;" +
            "-fx-padding: 5px 15px;"
        );
        
        TextField searchField = new TextField(searchQuery);
        searchField.setPromptText("Search...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-border: none; -fx-background-color: transparent;");
        
        Button searchBtn = new Button("🔍");
        searchBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        searchBtn.setOnAction(e -> {
            String newQuery = searchField.getText().trim();
            if (!newQuery.isEmpty()) {
                searchQuery = newQuery;
                stage.setTitle("Search Results: " + searchQuery);
                performSearch();
            }
        });
        
        searchBox.getChildren().addAll(searchField, searchBtn);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // User info
        Label welcomeLabel = new Label("Welcome, " + currentUser.getName());
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        
        headerContent.getChildren().addAll(backBtn, logo, searchBox, spacer, welcomeLabel);
        header.getChildren().add(headerContent);
        
        return header;
    }
    
    /**
     * Create content
     */
    private VBox createContent() {
        VBox content = new VBox(20);
        content.setStyle("-fx-padding: 20px;");
        
        // Results summary
        resultsSummaryLabel = new Label("Searching...");
        resultsSummaryLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        // Tabs
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: white; -fx-tab-min-height: 40px;");
        
        // People tab
        Tab peopleTab = new Tab("People");
        peopleTab.setClosable(false);
        peopleTab.setContent(createPeopleTab());
        
        // Posts tab
        Tab postsTab = new Tab("Posts");
        postsTab.setClosable(false);
        postsTab.setContent(createPostsTab());
        
        tabPane.getTabs().addAll(peopleTab, postsTab);
        
        content.getChildren().addAll(resultsSummaryLabel, tabPane);
        
        return content;
    }
    
    /**
     * Create people tab
     */
    private VBox createPeopleTab() {
        VBox tabContent = new VBox(20);
        tabContent.setStyle("-fx-padding: 20px; -fx-background-color: #f0f2f5;");
        
        // Users container
        usersContainer = new VBox(15);
        
        ScrollPane scrollPane = new ScrollPane(usersContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(500);
        
        tabContent.getChildren().add(scrollPane);
        
        return tabContent;
    }
    
    /**
     * Create posts tab
     */
    private VBox createPostsTab() {
        VBox tabContent = new VBox(20);
        tabContent.setStyle("-fx-padding: 20px; -fx-background-color: #f0f2f5;");
        
        // Posts container
        postsContainer = new VBox(15);
        
        ScrollPane scrollPane = new ScrollPane(postsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(500);
        
        tabContent.getChildren().add(scrollPane);
        
        return tabContent;
    }
    
    /**
     * Perform search - تم التعديل هنا
     */
    private void performSearch() {
        // Search users
        List<User> users = userController.searchUsers(searchQuery);
        
        // Search posts - تم التعديل: استخدام ArrayList بدلاً من List.of()
        List<Post> posts = new ArrayList<>(); // Placeholder for now
        
        // Update summary
        resultsSummaryLabel.setText("Found " + users.size() + " people and " + posts.size() + " posts");
        
        // Display users
        displayUsers(users);
        
        // Display posts
        displayPosts(posts);
    }
    
    /**
     * Display users
     */
    private void displayUsers(List<User> users) {
        usersContainer.getChildren().clear();
        
        if (users.isEmpty()) {
            VBox emptyBox = new VBox(20);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setStyle("-fx-padding: 50px; -fx-background-color: white; -fx-background-radius: 10px;");
            
            Label emptyLabel = new Label("No people found");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
            
            emptyBox.getChildren().add(emptyLabel);
            usersContainer.getChildren().add(emptyBox);
        } else {
            for (User user : users) {
                HBox userBox = createUserResultBox(user);
                usersContainer.getChildren().add(userBox);
            }
        }
    }
    
    /**
     * Display posts
     */
    private void displayPosts(List<Post> posts) {
        postsContainer.getChildren().clear();
        
        if (posts.isEmpty()) {
            VBox emptyBox = new VBox(20);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setStyle("-fx-padding: 50px; -fx-background-color: white; -fx-background-radius: 10px;");
            
            Label emptyLabel = new Label("No posts found");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
            
            emptyBox.getChildren().add(emptyLabel);
            postsContainer.getChildren().add(emptyBox);
        } else {
            for (Post post : posts) {
                VBox postBox = createPostBox(post);
                postsContainer.getChildren().add(postBox);
            }
        }
    }
    
    /**
     * Create user result box
     */
    private HBox createUserResultBox(User user) {
        HBox box = new HBox(15);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 15px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);" +
            "-fx-cursor: hand;"
        );
        box.setAlignment(Pos.CENTER_LEFT);
        
        // Profile picture
        ImageView profilePic = new ImageView();
        profilePic.setFitWidth(50);
        profilePic.setFitHeight(50);
        profilePic.setStyle("-fx-background-radius: 25px; -fx-border-radius: 25px;");
        
        if (user.getProfilePicture() != null) {
            ImageUtils.setImage(profilePic, user.getProfilePicture());
        }
        
        // User details
        VBox detailsBox = new VBox(5);
        
        Label nameLabel = new Label(user.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        
        Label emailLabel = new Label(user.getEmail());
        emailLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        
        detailsBox.getChildren().addAll(nameLabel, emailLabel);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // View profile button
        Button viewBtn = new Button("View Profile");
        viewBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 8px 15px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        viewBtn.setOnAction(e -> {
            ProfileView profileView = new ProfileView(currentUser, user);
            profileView.start(new Stage());
        });
        
        box.getChildren().addAll(profilePic, detailsBox, spacer, viewBtn);
        
        return box;
    }
    
    /**
     * Create post box
     */
    private VBox createPostBox(Post post) {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 20px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);"
        );
        
        // Post header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        ImageView profilePic = new ImageView();
        profilePic.setFitWidth(40);
        profilePic.setFitHeight(40);
        profilePic.setStyle("-fx-background-radius: 20px; -fx-border-radius: 20px;");
        
        if (post.getUser() != null && post.getUser().getProfilePicture() != null) {
            ImageUtils.setImage(profilePic, post.getUser().getProfilePicture());
        }
        
        VBox userInfo = new VBox(2);
        Label nameLabel = new Label(post.getUser() != null ? post.getUser().getName() : "Unknown User");
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Label timeLabel = new Label(DateUtils.getRelativeTime(post.getCreatedAt()));
        timeLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        
        userInfo.getChildren().addAll(nameLabel, timeLabel);
        
        header.getChildren().addAll(profilePic, userInfo);
        
        // Post content with highlighted search term
        String content = post.getContent();
        Label contentLabel = new Label(content);
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10px 0;");
        
        // Highlight search term (simplified - you might want to use TextFlow for actual highlighting)
        if (content.toLowerCase().contains(searchQuery.toLowerCase())) {
            contentLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10px 0; -fx-background-color: #fff3cd;");
        }
        
        // View post button
        Button viewBtn = new Button("View Post");
        viewBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 5px 15px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        viewBtn.setOnAction(e -> {
            // You might want to create a PostDetailView
            AlertUtils.showInfo("Post", "View post details - To be implemented");
        });
        
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.getChildren().add(viewBtn);
        
        box.getChildren().addAll(header, contentLabel, footer);
        
        return box;
    }
}