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
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.User;
import model.PrivacySettings;
import controller.PrivacyController;
import utils.AlertUtils;

public class PrivacySettingsView {
    
    private Stage stage;
    private User currentUser;
    private PrivacySettings settings;
    
    private PrivacyController privacyController;
    
    // UI Components
    private ComboBox<String> defaultPostCombo;
    private ComboBox<String> friendRequestsCombo;
    private ComboBox<String> profileVisibilityCombo;
    private ComboBox<String> commentPrivacyCombo;
    private ComboBox<String> friendsListCombo;
    private ComboBox<String> taggingCombo;
    
    // Store save values for each combo box
    private String[] defaultPostValues = {"public", "friends", "private"};
    private String[] friendRequestsValues = {"everyone", "friends_of_friends", "no_one"};
    private String[] profileVisibilityValues = {"public", "friends", "private"};
    private String[] commentPrivacyValues = {"everyone", "friends", "no_one"};
    private String[] friendsListValues = {"public", "friends", "private"};
    private String[] taggingValues = {"everyone", "friends", "no_one"};
    
    public PrivacySettingsView(User currentUser) {
        this.currentUser = currentUser;
        this.privacyController = new PrivacyController();
        this.settings = privacyController.getUserPrivacySettings(currentUser.getId());
    }
    
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Privacy Settings");
        stage.setMaximized(true);
        
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f0f2f5;");
        
        // Header
        VBox header = createHeader();
        mainLayout.setTop(header);
        
        // Center content
        ScrollPane scrollPane = new ScrollPane(createCenterContent());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        mainLayout.setCenter(scrollPane);
        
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
        Label title = new Label("Privacy Settings");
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
     * Create center content
     */
    private VBox createCenterContent() {
        VBox center = new VBox(20);
        center.setStyle("-fx-padding: 20px;");
        center.setAlignment(Pos.TOP_CENTER);
        
        // Settings container
        VBox settingsContainer = new VBox(20);
        settingsContainer.setStyle(
            "-fx-background-color: white;" +
            "-fx-padding: 30px;" +
            "-fx-background-radius: 10px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        settingsContainer.setMaxWidth(700);
        settingsContainer.setAlignment(Pos.TOP_LEFT);
        
        // Title
        Label title = new Label("Privacy Settings");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #333; -fx-padding: 0 0 10 0;");
        
        // Description
        Label description = new Label("Control who can see your content and how people can interact with you.");
        description.setStyle("-fx-text-fill: #666; -fx-font-size: 14px; -fx-padding: 0 0 20 0;");
        description.setWrapText(true);
        
        // Default Post Privacy
        VBox defaultPostBox = createSettingSection(
            "Default Post Privacy",
            "Choose who can see your posts by default",
            new String[]{"Public", "Friends Only", "Only Me"},
            defaultPostValues,
            settings.getDefaultPostPrivacy(),
            0
        );
        defaultPostCombo = (ComboBox<String>) ((VBox) defaultPostBox.getChildren().get(2)).getChildren().get(0);
        
        // Who can send you friend requests
        VBox friendRequestsBox = createSettingSection(
            "Friend Requests",
            "Who can send you friend requests?",
            new String[]{"Everyone", "Friends of Friends", "No One"},
            friendRequestsValues,
            settings.getWhoCanSendRequests(),
            1
        );
        friendRequestsCombo = (ComboBox<String>) ((VBox) friendRequestsBox.getChildren().get(2)).getChildren().get(0);
        
        // Profile Visibility
        VBox profileVisibilityBox = createSettingSection(
            "Profile Visibility",
            "Who can see your profile?",
            new String[]{"Public", "Friends Only", "Only Me"},
            profileVisibilityValues,
            settings.getProfileVisibility(),
            2
        );
        profileVisibilityCombo = (ComboBox<String>) ((VBox) profileVisibilityBox.getChildren().get(2)).getChildren().get(0);
        
        // Who can comment on your posts
        VBox commentPrivacyBox = createSettingSection(
            "Comment Privacy",
            "Who can comment on your posts?",
            new String[]{"Everyone", "Friends Only", "No One"},
            commentPrivacyValues,
            settings.getWhoCanComment(),
            3
        );
        commentPrivacyCombo = (ComboBox<String>) ((VBox) commentPrivacyBox.getChildren().get(2)).getChildren().get(0);
        
        // Who can see your friends list
        VBox friendsListBox = createSettingSection(
            "Friends List",
            "Who can see your friends list?",
            new String[]{"Public", "Friends Only", "Only Me"},
            friendsListValues,
            settings.getFriendsListVisibility(),
            4
        );
        friendsListCombo = (ComboBox<String>) ((VBox) friendsListBox.getChildren().get(2)).getChildren().get(0);
        
        // Tagging
        VBox taggingBox = createSettingSection(
            "Tagging",
            "Who can tag you in posts?",
            new String[]{"Everyone", "Friends Only", "No One"},
            taggingValues,
            settings.getTaggingPermission(),
            5
        );
        taggingCombo = (ComboBox<String>) ((VBox) taggingBox.getChildren().get(2)).getChildren().get(0);
        
        // Save button
        Button saveBtn = new Button("Save Settings");
        saveBtn.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12px 30px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> saveSettings());
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(
            "-fx-background-color: #6c757d;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 10px 25px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;"
        );
        cancelBtn.setOnAction(e -> stage.close());
        
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(30, 0, 10, 0));
        buttonBox.getChildren().addAll(saveBtn, cancelBtn);
        
        settingsContainer.getChildren().addAll(
            title, 
            description,
            defaultPostBox,
            friendRequestsBox,
            profileVisibilityBox,
            commentPrivacyBox,
            friendsListBox,
            taggingBox,
            buttonBox
        );
        
        center.getChildren().add(settingsContainer);
        
        return center;
    }
    
    /**
     * Create setting section
     */
    private VBox createSettingSection(String title, String description, String[] displayValues, String[] saveValues, String currentValue, int index) {
        VBox section = new VBox(8);
        section.setStyle("-fx-padding: 15px; -fx-background-color: #f8f9fa; -fx-background-radius: 8px;");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        descLabel.setWrapText(true);
        
        VBox comboBoxContainer = new VBox(5);
        
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(displayValues);
        
        // Set current value
        for (int i = 0; i < saveValues.length; i++) {
            if (saveValues[i].equals(currentValue)) {
                comboBox.setValue(displayValues[i]);
                break;
            }
        }
        
        comboBox.setMaxWidth(350);
        comboBox.setStyle("-fx-font-size: 14px; -fx-padding: 5px;");
        
        // Store index to identify which combo box this is
        comboBox.setUserData(index);
        
        comboBoxContainer.getChildren().add(comboBox);
        
        section.getChildren().addAll(titleLabel, descLabel, comboBoxContainer);
        
        return section;
    }
    
    /**
     * Save settings
     */
    private void saveSettings() {
        // Update settings object with selected values
        settings.setDefaultPostPrivacy(getComboBoxValue(defaultPostCombo, defaultPostValues));
        settings.setWhoCanSendRequests(getComboBoxValue(friendRequestsCombo, friendRequestsValues));
        settings.setProfileVisibility(getComboBoxValue(profileVisibilityCombo, profileVisibilityValues));
        settings.setWhoCanComment(getComboBoxValue(commentPrivacyCombo, commentPrivacyValues));
        settings.setFriendsListVisibility(getComboBoxValue(friendsListCombo, friendsListValues));
        settings.setTaggingPermission(getComboBoxValue(taggingCombo, taggingValues));
        
        // Save to database
        if (privacyController.updatePrivacySettings(settings)) {
            AlertUtils.showSuccess("Success", "Privacy settings saved successfully!");
            stage.close();
        } else {
            AlertUtils.showError("Error", "Failed to save privacy settings");
        }
    }
    
    /**
     * Get selected value from combo box
     */
    private String getComboBoxValue(ComboBox<String> comboBox, String[] saveValues) {
        int selectedIndex = comboBox.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < saveValues.length) {
            return saveValues[selectedIndex];
        }
        return saveValues[0];
    }
}