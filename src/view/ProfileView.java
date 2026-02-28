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
import javafx.stage.Modality;
import controller.PostController;
import controller.UserController;
import controller.FriendController;
import model.Post;
import model.User;
import utils.AlertUtils;
import utils.ImageUtils;
import utils.ValidationUtils;

import java.io.File;
import java.util.List;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;
import javafx.scene.Node;

public class ProfileView {
    
    private Stage stage;
    private User currentUser;
    private User profileUser;
    
    private UserController userController;
    private PostController postController;
    private FriendController friendController;
    
    private VBox postsContainer;
    private Label friendCountLabel;
    private Button actionButton;
    
    public ProfileView(User currentUser) {
        this.currentUser = currentUser;
        this.profileUser = currentUser; // Default to current user
        this.userController = new UserController();
        this.postController = new PostController();
        this.friendController = new FriendController();
    }
    
    public ProfileView(User currentUser, User profileUser) {
        this.currentUser = currentUser;
        this.profileUser = profileUser;
        this.userController = new UserController();
        this.postController = new PostController();
        this.friendController = new FriendController();
    }
    
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle(profileUser.getId() == currentUser.getId() ? 
                      "My Profile" : profileUser.getName() + "'s Profile");
        stage.setMaximized(true);
        
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f0f2f5;");
        
        // Create header
        VBox header = createHeader();
        mainLayout.setTop(header);
        
        // Create profile content
        ScrollPane scrollPane = new ScrollPane(createProfileContent());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        mainLayout.setCenter(scrollPane);
        
        Scene scene = new Scene(mainLayout, 1000, 800);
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
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // User info
        Label welcomeLabel = new Label("Welcome, " + currentUser.getName());
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        
        headerContent.getChildren().addAll(backBtn, logo, spacer, welcomeLabel);
        header.getChildren().add(headerContent);
        
        return header;
    }
    
    /**
     * Create profile content
     */
    private VBox createProfileContent() {
        VBox content = new VBox(20);
        content.setStyle("-fx-padding: 20px;");
        content.setAlignment(Pos.TOP_CENTER);
        
        // Cover photo (simulated)
        VBox coverBox = new VBox();
        coverBox.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-min-height: 200px;" +
            "-fx-background-radius: 10px 10px 0 0;"
        );
        
        // Profile info card
        HBox profileCard = createProfileCard();
        
        // Tabs
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: white; -fx-tab-min-height: 40px;");
        
        // Posts tab
        Tab postsTab = new Tab("Posts");
        postsTab.setClosable(false);
        postsTab.setContent(createPostsTab());
        
        // About tab
        Tab aboutTab = new Tab("About");
        aboutTab.setClosable(false);
        aboutTab.setContent(createAboutTab());
        
        // Friends tab
        Tab friendsTab = new Tab("Friends");
        friendsTab.setClosable(false);
        friendsTab.setContent(createFriendsTab());
        
        // Photos tab
        Tab photosTab = new Tab("Photos");
        photosTab.setClosable(false);
        photosTab.setContent(createPhotosTab());
        
        tabPane.getTabs().addAll(postsTab, aboutTab, friendsTab, photosTab);
        
        content.getChildren().addAll(coverBox, profileCard, tabPane);
        
        return content;
    }
    
    /**
     * Create profile card - مع صورة افتراضية
     */

    
    
    /**
 * Create profile card - مع صورة افتراضية (حرف أول من الاسم)
 */
private HBox createProfileCard() {
    HBox card = new HBox(30);
    card.setStyle(
        "-fx-background-color: white;" +
        "-fx-padding: 20px;" +
        "-fx-background-radius: 10px;" +
        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);"
    );
    card.setAlignment(Pos.CENTER_LEFT);
    card.setMaxWidth(800);
    
    // Profile picture container
    VBox picBox = new VBox(10);
    picBox.setAlignment(Pos.CENTER);
    
    // ✅ صورة البروفايل (حقيقية أو افتراضية)
    Node profileNode;
    
    if (profileUser.getProfilePicture() != null && !profileUser.getProfilePicture().isEmpty()) {
        // صورة حقيقية
        ImageView profilePic = new ImageView();
        profilePic.setFitWidth(150);
        profilePic.setFitHeight(150);
        profilePic.setStyle(
            "-fx-background-radius: 75px;" +
            "-fx-border-radius: 75px;" +
            "-fx-border-color: #4267B2;" +
            "-fx-border-width: 3px;"
        );
        ImageUtils.setImage(profilePic, profileUser.getProfilePicture());
        profileNode = profilePic;
    } else {
        // ✅ صورة افتراضية - حرف أول من الاسم مع خلفية متدرجة
        String firstLetter = profileUser.getName().substring(0, 1).toUpperCase();
        
        // إنشاء StackPane للخلفية المتدرجة والحرف
        StackPane avatarStack = new StackPane();
        avatarStack.setPrefSize(150, 150);
        avatarStack.setMaxSize(150, 150);
        avatarStack.setMinSize(150, 150);
        
        // خلفية دائرية بتدرج لوني
        Region background = new Region();
        background.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #667eea, #764ba2);" +
            "-fx-background-radius: 75px;"
        );
        background.setPrefSize(150, 150);
        
        // الحرف
        Label avatarLabel = new Label(firstLetter);
        avatarLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 60px;" +
            "-fx-font-weight: bold;"
        );
        
        avatarStack.getChildren().addAll(background, avatarLabel);
        profileNode = avatarStack;
    }
    
    picBox.getChildren().add(profileNode);
    
    // زر تغيير الصورة (للمستخدم نفسه فقط)
    if (profileUser.getId() == currentUser.getId()) {
        Button changePicBtn = new Button("Change Photo");
        changePicBtn.setStyle(
            "-fx-background-color: #f0f2f5;" +
            "-fx-text-fill: #333;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 5px 10px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        changePicBtn.setOnAction(e -> changeProfilePicture());
        picBox.getChildren().add(changePicBtn);
    }
    
    // User info
    VBox infoBox = new VBox(10);
    infoBox.setAlignment(Pos.CENTER_LEFT);
    
    Label nameLabel = new Label(profileUser.getName());
    nameLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #333;");
    
    // Bio
    Label bioLabel = new Label(profileUser.getBio() != null ? profileUser.getBio() : "No bio yet");
    bioLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
    bioLabel.setWrapText(true);
    bioLabel.setMaxWidth(400);
    
    // Stats
    HBox statsBox = new HBox(30);
    statsBox.setStyle("-fx-padding: 10px 0;");
    
    // Get friend count
    int friendCount = friendController.getFriendCount(profileUser.getId());
    
    VBox postsStat = createStatBox("Posts", String.valueOf(getPostCount()));
    VBox friendsStat = createStatBox("Friends", String.valueOf(friendCount));
    
    statsBox.getChildren().addAll(postsStat, friendsStat);
    
    // Action button
    actionButton = createActionButton();
    
    infoBox.getChildren().addAll(nameLabel, bioLabel, statsBox, actionButton);
    
    card.getChildren().addAll(picBox, infoBox);
    
    return card;
}


    /**
     * Create an avatar with the first letter of the name
     */
    private Image createInitialsAvatar(String name) {
        if (name == null || name.isEmpty()) {
            name = "U";
        }
        
        String firstLetter = name.substring(0, 1).toUpperCase();
        
        Canvas canvas = new Canvas(150, 150);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        gc.setFill(Color.web("#4267B2"));
        gc.fillOval(0, 0, 150, 150);
        
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 80));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(firstLetter, 75, 75);
        
        WritableImage writableImage = new WritableImage(150, 150);
        canvas.snapshot(null, writableImage);
        
        return writableImage;
    }

  
    private VBox createStatBox(String label, String value) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Label labelLabel = new Label(label);
        labelLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        
        box.getChildren().addAll(valueLabel, labelLabel);
        return box;
    }
    
    /**
     * Create action button based on relationship
     */
    private Button createActionButton() {
        Button button = new Button();
        button.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8px 20px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        
        if (profileUser.getId() == currentUser.getId()) {
            button.setText("Edit Profile");
            button.setOnAction(e -> editProfile());
        } else {
            String status = friendController.getFriendStatus(currentUser.getId(), profileUser.getId());
            
            switch (status) {
                case "accepted":
                    button.setText("Friends ✓");
                    button.setStyle(
                        "-fx-background-color: #48bb78;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8px 20px;" +
                        "-fx-background-radius: 5px;" +
                        "-fx-cursor: hand;"
                    );
                    button.setOnAction(e -> unfriend());
                    break;
                    
                case "pending":
                    button.setText("Request Sent");
                    button.setDisable(true);
                    break;
                    
                case "request_received":
                    button.setText("Accept Request");
                    button.setOnAction(e -> acceptFriendRequest());
                    break;
                    
                default:
                    button.setText("Add Friend");
                    button.setOnAction(e -> sendFriendRequest());
                    break;
            }
        }
        
        return button;
    }
    
    /**
     * Get post count
     */
    private int getPostCount() {
        List<Post> posts = postController.getPostsByUser(profileUser.getId(), currentUser.getId());
        return posts.size();
    }
    
    /**
     * Create posts tab
     */
    private VBox createPostsTab() {
        VBox tabContent = new VBox(20);
        tabContent.setStyle("-fx-padding: 20px; -fx-background-color: #f0f2f5;");
        
        if (profileUser.getId() == currentUser.getId()) {
            Button createPostBtn = new Button("+ Create Post");
            createPostBtn.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;"
            );
            createPostBtn.setMaxWidth(200);
            createPostBtn.setOnAction(e -> showCreatePostDialog());
            tabContent.getChildren().add(createPostBtn);
        }
        
        postsContainer = new VBox(20);
        loadUserPosts();
        tabContent.getChildren().add(postsContainer);
        
        return tabContent;
    }
    
    /**
     * Load user posts
     */
    private void loadUserPosts() {
        postsContainer.getChildren().clear();
        
        List<Post> posts = postController.getPostsByUser(profileUser.getId(), currentUser.getId());
        
        if (posts.isEmpty()) {
            VBox emptyBox = new VBox(20);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setStyle("-fx-padding: 50px; -fx-background-color: white; -fx-background-radius: 10px;");
            
            Label emptyLabel = new Label("No posts yet");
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
     * Create post box - مع صورة افتراضية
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
        
        if (profileUser.getProfilePicture() != null && !profileUser.getProfilePicture().isEmpty()) {
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(40);
            profilePic.setFitHeight(40);
            profilePic.setStyle("-fx-background-radius: 20px; -fx-border-radius: 20px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, profileUser.getProfilePicture());
            profileNode = profilePic;
        } else {
            String firstLetter = profileUser.getName().substring(0, 1).toUpperCase();
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 40px;" +
                "-fx-min-height: 40px;" +
                "-fx-max-width: 40px;" +
                "-fx-max-height: 40px;" +
                "-fx-background-radius: 20px;" +
                "-fx-alignment: center;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 1px;"
            );
            profileNode = avatarLabel;
        }
        
        VBox userInfo = new VBox(2);
        Label nameLabel = new Label(profileUser.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Label timeLabel = new Label(post.getCreatedAt().toString());
        timeLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        
        userInfo.getChildren().addAll(nameLabel, timeLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label privacyLabel = new Label(getPrivacyIcon(post.getPrivacy()));
        privacyLabel.setStyle("-fx-font-size: 16px;");
        
        header.getChildren().addAll(profileNode, userInfo, spacer, privacyLabel);
        
        Label contentLabel = new Label(post.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10px 0;");
        
        ImageView postImage = null;
        if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
            postImage = new ImageView();
            postImage.setFitWidth(500);
            postImage.setPreserveRatio(true);
            ImageUtils.setImage(postImage, post.getImagePath());
        }
        
        HBox stats = new HBox(20);
        stats.setStyle("-fx-padding: 10px 0; -fx-border-color: #e0e0e0; -fx-border-width: 1px 0;");
        
        Label likesLabel = new Label("❤️ " + post.getLikesCount() + " likes");
        likesLabel.setStyle("-fx-text-fill: #666;");
        
        Label commentsLabel = new Label("💬 " + post.getCommentsCount() + " comments");
        commentsLabel.setStyle("-fx-text-fill: #666;");
        
        stats.getChildren().addAll(likesLabel, commentsLabel);
        
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        
        if (profileUser.getId() == currentUser.getId()) {
            Button deleteBtn = new Button("Delete");
            deleteBtn.setStyle(
                "-fx-background-color: #dc3545;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 5px 15px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;"
            );
            deleteBtn.setOnAction(e -> deletePost(post));
            actions.getChildren().add(deleteBtn);
        }
        
        box.getChildren().addAll(header, contentLabel);
        if (postImage != null) {
            box.getChildren().add(postImage);
        }
        box.getChildren().addAll(stats, actions);
        
        return box;
    }
    
    /**
     * Delete post
     */
    private void deletePost(Post post) {
        boolean confirm = AlertUtils.showConfirmation("Delete Post", 
            "Are you sure you want to delete this post?");
        
        if (confirm) {
            if (postController.deletePost(post.getId(), currentUser.getId())) {
                AlertUtils.showSuccess("Success", "Post deleted successfully!");
                loadUserPosts();
            } else {
                AlertUtils.showError("Error", "Failed to delete post");
            }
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
     * Create about tab
     */
    private VBox createAboutTab() {
        VBox tabContent = new VBox(20);
        tabContent.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        
        VBox basicInfo = new VBox(10);
        basicInfo.setStyle("-fx-padding: 20px; -fx-background-color: #f8f9fa; -fx-background-radius: 10px;");
        
        Label basicTitle = new Label("Basic Information");
        basicTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(20);
        infoGrid.setVgap(10);
        
        infoGrid.add(new Label("Name:"), 0, 0);
        infoGrid.add(new Label(profileUser.getName()), 1, 0);
        
        infoGrid.add(new Label("Email:"), 0, 1);
        infoGrid.add(new Label(profileUser.getEmail()), 1, 1);
        
        infoGrid.add(new Label("Bio:"), 0, 2);
        infoGrid.add(new Label(profileUser.getBio() != null ? profileUser.getBio() : "No bio"), 1, 2);
        
        infoGrid.add(new Label("Member since:"), 0, 3);
        infoGrid.add(new Label(profileUser.getCreatedAt() != null ? 
            profileUser.getCreatedAt().toLocalDate().toString() : "N/A"), 1, 3);
        
        basicInfo.getChildren().addAll(basicTitle, infoGrid);
        tabContent.getChildren().add(basicInfo);
        
        return tabContent;
    }
    
    /**
     * Create friends tab
     */
    private VBox createFriendsTab() {
        VBox tabContent = new VBox(20);
        tabContent.setStyle("-fx-padding: 20px; -fx-background-color: #f0f2f5;");
        
        Label title = new Label("Friends");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        FlowPane friendsGrid = new FlowPane();
        friendsGrid.setHgap(20);
        friendsGrid.setVgap(20);
        
        List<User> friends = friendController.getFriendsList(profileUser.getId());
        
        if (friends.isEmpty()) {
            Label noFriends = new Label("No friends yet");
            noFriends.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            friendsGrid.getChildren().add(noFriends);
        } else {
            for (User friend : friends) {
                VBox friendBox = createFriendBox(friend);
                friendsGrid.getChildren().add(friendBox);
            }
        }
        
        tabContent.getChildren().addAll(title, friendsGrid);
        
        return tabContent;
    }
    
    /**
     * Create friend box - مع صورة افتراضية
     */
    private VBox createFriendBox(User friend) {
        VBox box = new VBox(10);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 15px;" +
            "-fx-background-radius: 10px;" +
            "-fx-alignment: CENTER;" +
            "-fx-pref-width: 150px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);" +
            "-fx-cursor: hand;"
        );
        
        Node friendProfileNode;
        
        if (friend.getProfilePicture() != null && !friend.getProfilePicture().isEmpty()) {
            ImageView profilePic = new ImageView();
            profilePic.setFitWidth(80);
            profilePic.setFitHeight(80);
            profilePic.setStyle("-fx-background-radius: 40px; -fx-border-radius: 40px; -fx-border-color: #4267B2; -fx-border-width: 1px;");
            ImageUtils.setImage(profilePic, friend.getProfilePicture());
            friendProfileNode = profilePic;
        } else {
            String firstLetter = friend.getName().substring(0, 1).toUpperCase();
            Label avatarLabel = new Label(firstLetter);
            avatarLabel.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-min-width: 80px;" +
                "-fx-min-height: 80px;" +
                "-fx-max-width: 80px;" +
                "-fx-max-height: 80px;" +
                "-fx-background-radius: 40px;" +
                "-fx-alignment: center;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 2px;" +
                "-fx-border-radius: 40px;"
            );
            friendProfileNode = avatarLabel;
        }
        
        Label nameLabel = new Label(friend.getName());
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        
        box.getChildren().addAll(friendProfileNode, nameLabel);
        
        box.setOnMouseClicked(e -> {
            ProfileView friendProfile = new ProfileView(currentUser, friend);
            friendProfile.start(new Stage());
        });
        
        return box;
    }
    
    /**
     * Create photos tab
     */
    private VBox createPhotosTab() {
        VBox tabContent = new VBox(20);
        tabContent.setStyle("-fx-padding: 20px; -fx-background-color: #f0f2f5;");
        
        Label title = new Label("Photos");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        FlowPane photosGrid = new FlowPane();
        photosGrid.setHgap(10);
        photosGrid.setVgap(10);
        
        List<Post> posts = postController.getPostsByUser(profileUser.getId(), currentUser.getId());
        boolean hasPhotos = false;
        
        for (Post post : posts) {
            if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
                hasPhotos = true;
                VBox photoBox = createPhotoBox(post);
                photosGrid.getChildren().add(photoBox);
            }
        }
        
        if (!hasPhotos) {
            Label noPhotos = new Label("No photos yet");
            noPhotos.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            photosGrid.getChildren().add(noPhotos);
        }
        
        tabContent.getChildren().addAll(title, photosGrid);
        
        return tabContent;
    }
    
    /**
     * Create photo box - مع صورة افتراضية
     */
    private VBox createPhotoBox(Post post) {
        VBox box = new VBox(5);
        box.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 10px;" +
            "-fx-background-radius: 5px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);"
        );
        
        Node imageNode;
        
        if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
            ImageView image = new ImageView();
            image.setFitWidth(150);
            image.setFitHeight(150);
            image.setPreserveRatio(true);
            ImageUtils.setImage(image, post.getImagePath());
            imageNode = image;
        } else {
            Label placeholder = new Label("📷");
            placeholder.setStyle(
                "-fx-background-color: #f0f2f5;" +
                "-fx-text-fill: #666;" +
                "-fx-font-size: 40px;" +
                "-fx-min-width: 150px;" +
                "-fx-min-height: 150px;" +
                "-fx-max-width: 150px;" +
                "-fx-max-height: 150px;" +
                "-fx-alignment: center;"
            );
            imageNode = placeholder;
        }
        
        Label caption = new Label(post.getContent().length() > 30 ? 
            post.getContent().substring(0, 30) + "..." : post.getContent());
        caption.setStyle("-fx-font-size: 11px; -fx-text-fill: #333;");
        
        box.getChildren().addAll(imageNode, caption);
        
        return box;
    }
    
    /**
     * Show create post dialog
     */
    private void showCreatePostDialog() {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Create Post");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(500);
        
        Label titleLabel = new Label("Create New Post");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        HBox privacyBox = new HBox(10);
        privacyBox.setAlignment(Pos.CENTER_LEFT);
        
        Label privacyLabel = new Label("Privacy:");
        
        ComboBox<String> privacyCombo = new ComboBox<>();
        privacyCombo.getItems().addAll("Public", "Friends Only", "Private");
        privacyCombo.setValue("Public");
        
        privacyBox.getChildren().addAll(privacyLabel, privacyCombo);
        
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("What's on your mind?");
        contentArea.setPrefRowCount(5);
        contentArea.setWrapText(true);
        
        HBox imageBox = new HBox(10);
        imageBox.setAlignment(Pos.CENTER_LEFT);
        
        Button chooseImageBtn = new Button("Choose Image");
        Label imagePathLabel = new Label("No image selected");
        imagePathLabel.setStyle("-fx-text-fill: #666;");
        
        imageBox.getChildren().addAll(chooseImageBtn, imagePathLabel);
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand;");
        
        Button postBtn = new Button("Post");
        postBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand;");
        
        buttonBox.getChildren().addAll(cancelBtn, postBtn);
        
        layout.getChildren().addAll(titleLabel, privacyBox, contentArea, imageBox, buttonBox);
        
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
                loadUserPosts();
            } else {
                AlertUtils.showError("Error", "Failed to create post");
            }
        });
        
        dialogStage.showAndWait();
    }
    
    /**
     * Edit profile
     */
    private void editProfile() {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Edit Profile");
        
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20px; -fx-background-color: white;");
        layout.setPrefWidth(400);
        
        Label titleLabel = new Label("Edit Profile");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        VBox nameBox = new VBox(5);
        Label nameLabel = new Label("Name:");
        TextField nameField = new TextField(profileUser.getName());
        nameBox.getChildren().addAll(nameLabel, nameField);
        
        VBox bioBox = new VBox(5);
        Label bioLabel = new Label("Bio:");
        TextArea bioArea = new TextArea(profileUser.getBio());
        bioArea.setPrefRowCount(4);
        bioArea.setWrapText(true);
        bioBox.getChildren().addAll(bioLabel, bioArea);
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand;");
        
        Button saveBtn = new Button("Save");
        saveBtn.setStyle("-fx-background-color: #4267B2; -fx-text-fill: white; -fx-padding: 8px 20px; -fx-background-radius: 5px; -fx-cursor: hand;");
        
        buttonBox.getChildren().addAll(cancelBtn, saveBtn);
        
        layout.getChildren().addAll(titleLabel, nameBox, bioBox, buttonBox);
        
        Scene scene = new Scene(layout);
        dialogStage.setScene(scene);
        
        cancelBtn.setOnAction(e -> dialogStage.close());
        
        saveBtn.setOnAction(e -> {
            ValidationUtils.ValidationResult nameResult = ValidationUtils.validateName(nameField.getText());
            if (!nameResult.isValid()) {
                AlertUtils.showWarning("Validation Error", nameResult.getMessage());
                return;
            }
            
            ValidationUtils.ValidationResult bioResult = ValidationUtils.validateBio(bioArea.getText());
            if (!bioResult.isValid()) {
                AlertUtils.showWarning("Validation Error", bioResult.getMessage());
                return;
            }
            
            profileUser.setName(nameField.getText().trim());
            profileUser.setBio(bioArea.getText().trim());
            
            if (userController.updateUser(profileUser)) {
                AlertUtils.showSuccess("Success", "Profile updated successfully!");
                dialogStage.close();
                
                stage.close();
                ProfileView refreshedProfile = new ProfileView(currentUser);
                refreshedProfile.start(new Stage());
            } else {
                AlertUtils.showError("Error", "Failed to update profile");
            }
        });
        
        dialogStage.showAndWait();
    }
    
    /**
     * Change profile picture
     */
    private void changeProfilePicture() {
        File selectedFile = ImageUtils.chooseImage(stage);
        
        if (selectedFile != null) {
            try {
                String imagePath = ImageUtils.saveProfilePicture(selectedFile, currentUser.getId());
                currentUser.setProfilePicture(imagePath);
                
                if (userController.updateUser(currentUser)) {
                    AlertUtils.showSuccess("Success", "Profile picture updated!");
                    
                    stage.close();
                    ProfileView refreshedProfile = new ProfileView(currentUser);
                    refreshedProfile.start(new Stage());
                } else {
                    AlertUtils.showError("Error", "Failed to update profile picture");
                }
            } catch (Exception e) {
                AlertUtils.showException("Error", "Failed to save image", e);
            }
        }
    }
    
    /**
     * Send friend request
     */
    private void sendFriendRequest() {
        if (friendController.sendFriendRequest(currentUser.getId(), profileUser.getId())) {
            AlertUtils.showSuccess("Success", "Friend request sent!");
            actionButton.setText("Request Sent");
            actionButton.setDisable(true);
        } else {
            AlertUtils.showError("Error", "Failed to send friend request");
        }
    }
    
    /**
     * Accept friend request
     */
    private void acceptFriendRequest() {
        if (friendController.acceptFriendRequest(currentUser.getId(), profileUser.getId())) {
            AlertUtils.showSuccess("Success", "Friend request accepted!");
            
            stage.close();
            ProfileView refreshedProfile = new ProfileView(currentUser, profileUser);
            refreshedProfile.start(new Stage());
        } else {
            AlertUtils.showError("Error", "Failed to accept friend request");
        }
    }
    
    /**
     * Unfriend
     */
    private void unfriend() {
        boolean confirm = AlertUtils.showConfirmation("Unfriend", 
            "Are you sure you want to remove " + profileUser.getName() + " from your friends?");
        
        if (confirm) {
            if (friendController.removeFriend(currentUser.getId(), profileUser.getId())) {
                AlertUtils.showSuccess("Success", "Friend removed");
                
                stage.close();
                ProfileView refreshedProfile = new ProfileView(currentUser, profileUser);
                refreshedProfile.start(new Stage());
            } else {
                AlertUtils.showError("Error", "Failed to remove friend");
            }
        }
    }
}