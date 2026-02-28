/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import controller.UserController;
import model.User;
import utils.AlertUtils;

public class LoginView extends Application {
    
    private UserController userController;
    
    public LoginView() {
        userController = new UserController();
    }
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Social Media App - Login");
        
        // ✅ Full screen - تأكيد
        primaryStage.setMaximized(true);
        
        // Main layout with centering
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #4267B2, #344e86);");
        
        // Center container to hold the form
        VBox centerContainer = new VBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setPadding(new Insets(50));
        
        // Logo
        Label logo = new Label("📱 SocialApp");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 48px; -fx-font-weight: bold; -fx-padding: 0 0 20 0;");
        
        // Welcome label
        Label welcomeLabel = new Label("Welcome back!");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-padding: 0 0 20 0;");
        
        // Form container
        VBox formContainer = new VBox(20);
        formContainer.setStyle("-fx-background-color: white; -fx-padding: 40px; -fx-background-radius: 10px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        formContainer.setMaxWidth(450);
        formContainer.setAlignment(Pos.CENTER);
        
        // Form title
        Label formTitle = new Label("Sign In");
        formTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #333; -fx-padding: 0 0 10 0;");
        
        // Email field
        Label emailLabel = new Label("Email");
        emailLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14px;");
        
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(45);
        emailField.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-padding: 0 15px; -fx-text-fill: #333; -fx-prompt-text-fill: #999; -fx-border-color: #e0e0e0; -fx-border-radius: 5px;");
        emailField.setMaxWidth(400);
        
        // Password field
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14px;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(45);
        passwordField.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-padding: 0 15px; -fx-text-fill: #333; -fx-prompt-text-fill: #999; -fx-border-color: #e0e0e0; -fx-border-radius: 5px;");
        passwordField.setMaxWidth(400);
        
        // Buttons
        Button loginButton = new Button("Log In");
        loginButton.setStyle(
            "-fx-background-color: #4267B2;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-padding: 12px 20px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;" +
            "-fx-max-width: 400px;" +
            "-fx-min-width: 400px;"
        );
        
        // Hover effect for login button
        loginButton.setOnMouseEntered(e -> 
            loginButton.setStyle(
                "-fx-background-color: #365899;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 12px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;" +
                "-fx-max-width: 400px;" +
                "-fx-min-width: 400px;"
            )
        );
        loginButton.setOnMouseExited(e -> 
            loginButton.setStyle(
                "-fx-background-color: #4267B2;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 12px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;" +
                "-fx-max-width: 400px;" +
                "-fx-min-width: 400px;"
            )
        );
        
        // Divider
        HBox divider = new HBox(10);
        divider.setAlignment(Pos.CENTER);
        divider.setPadding(new Insets(10, 0, 10, 0));
        
        Label line1 = new Label("");
        line1.setStyle("-fx-background-color: #e0e0e0; -fx-pref-height: 1px; -fx-min-width: 120px; -fx-max-width: 120px;");
        
        Label orLabel = new Label("OR");
        orLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label line2 = new Label("");
        line2.setStyle("-fx-background-color: #e0e0e0; -fx-pref-height: 1px; -fx-min-width: 120px; -fx-max-width: 120px;");
        
        divider.getChildren().addAll(line1, orLabel, line2);
        
        Button registerButton = new Button("Create New Account");
        registerButton.setStyle(
            "-fx-background-color: #48bb78;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-padding: 12px 20px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;" +
            "-fx-max-width: 400px;" +
            "-fx-min-width: 400px;"
        );
        
        // Hover effect for register button
        registerButton.setOnMouseEntered(e -> 
            registerButton.setStyle(
                "-fx-background-color: #3ca369;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 12px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;" +
                "-fx-max-width: 400px;" +
                "-fx-min-width: 400px;"
            )
        );
        registerButton.setOnMouseExited(e -> 
            registerButton.setStyle(
                "-fx-background-color: #48bb78;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 12px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;" +
                "-fx-max-width: 400px;" +
                "-fx-min-width: 400px;"
            )
        );
        
        // Status label
        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px; -fx-padding: 10px 0 0 0;");
        
        // Add all to form container
        formContainer.getChildren().addAll(
            formTitle,
            emailLabel,
            emailField,
            passwordLabel,
            passwordField,
            loginButton,
            statusLabel,
            divider,
            registerButton
        );
        
        centerContainer.getChildren().addAll(logo, welcomeLabel, formContainer);
        root.setCenter(centerContainer);
        
        // Login button action
        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();
            
            if (email.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill all fields!");
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
            } else {
                User user = userController.loginUser(email, password);
                if (user != null) {
                    statusLabel.setText("Login successful!");
                    statusLabel.setStyle("-fx-text-fill: #48bb78; -fx-font-size: 14px;");
                    
                    // Close login window
                    Stage loginStage = (Stage) loginButton.getScene().getWindow();
                    loginStage.close();
                    
                    // Open MainView
                    javafx.application.Platform.runLater(() -> {
                        try {
                            MainView mainView = new MainView(user);
                            Stage mainStage = new Stage();
                            mainView.start(mainStage);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                    
                } else {
                    statusLabel.setText("Invalid email or password");
                    statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
                }
            }
        });
        
        registerButton.setOnAction(e -> {
            openRegisterWindow();
        });
        
        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Close application when login window is closed
        primaryStage.setOnCloseRequest(event -> {
            System.exit(0);
        });
    }
    
    private void openRegisterWindow() {
        Stage registerStage = new Stage();
        registerStage.setTitle("Create New Account");
        
        // ✅ Full screen for register too
        registerStage.setMaximized(true);
        
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #4267B2, #344e86);");
        
        VBox centerContainer = new VBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setPadding(new Insets(50));
        
        // Logo
        Label logo = new Label("📱 SocialApp");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 48px; -fx-font-weight: bold; -fx-padding: 0 0 20 0;");
        
        // Form container
        VBox formContainer = new VBox(15);
        formContainer.setStyle("-fx-background-color: white; -fx-padding: 40px; -fx-background-radius: 10px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        formContainer.setMaxWidth(450);
        formContainer.setAlignment(Pos.CENTER);
        
        Label formTitle = new Label("Sign Up");
        formTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        // Name field
        Label nameLabel = new Label("Full Name");
        nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14px;");
        
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your full name");
        nameField.setPrefHeight(45);
        nameField.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-padding: 0 15px; -fx-text-fill: #333; -fx-prompt-text-fill: #999; -fx-border-color: #e0e0e0; -fx-border-radius: 5px;");
        nameField.setMaxWidth(400);
        
        // Email field
        Label emailLabel = new Label("Email");
        emailLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14px;");
        
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(45);
        emailField.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-padding: 0 15px; -fx-text-fill: #333; -fx-prompt-text-fill: #999; -fx-border-color: #e0e0e0; -fx-border-radius: 5px;");
        emailField.setMaxWidth(400);
        
        // Password field
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14px;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(45);
        passwordField.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-padding: 0 15px; -fx-text-fill: #333; -fx-prompt-text-fill: #999; -fx-border-color: #e0e0e0; -fx-border-radius: 5px;");
        passwordField.setMaxWidth(400);
        
        // Confirm password field
        Label confirmLabel = new Label("Confirm Password");
        confirmLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14px;");
        
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your password");
        confirmPasswordField.setPrefHeight(45);
        confirmPasswordField.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 5px; -fx-padding: 0 15px; -fx-text-fill: #333; -fx-prompt-text-fill: #999; -fx-border-color: #e0e0e0; -fx-border-radius: 5px;");
        confirmPasswordField.setMaxWidth(400);
        
        // Register button
        Button registerBtn = new Button("Create Account");
        registerBtn.setStyle(
            "-fx-background-color: #48bb78;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-padding: 12px 20px;" +
            "-fx-background-radius: 5px;" +
            "-fx-cursor: hand;" +
            "-fx-max-width: 400px;" +
            "-fx-min-width: 400px;"
        );
        
        // Hover effect
        registerBtn.setOnMouseEntered(e -> 
            registerBtn.setStyle(
                "-fx-background-color: #3ca369;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 12px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;" +
                "-fx-max-width: 400px;" +
                "-fx-min-width: 400px;"
            )
        );
        registerBtn.setOnMouseExited(e -> 
            registerBtn.setStyle(
                "-fx-background-color: #48bb78;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 12px 20px;" +
                "-fx-background-radius: 5px;" +
                "-fx-cursor: hand;" +
                "-fx-max-width: 400px;" +
                "-fx-min-width: 400px;"
            )
        );
        
        // Status label
        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
        
        formContainer.getChildren().addAll(
            formTitle,
            nameLabel,
            nameField,
            emailLabel,
            emailField,
            passwordLabel,
            passwordField,
            confirmLabel,
            confirmPasswordField,
            registerBtn,
            statusLabel
        );
        
        centerContainer.getChildren().addAll(logo, formContainer);
        root.setCenter(centerContainer);
        
        registerBtn.setOnAction(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String password = passwordField.getText();
            String confirm = confirmPasswordField.getText();
            
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill all fields");
                return;
            }
            
            if (!password.equals(confirm)) {
                statusLabel.setText("Passwords do not match");
                return;
            }
            
            User user = new User(name, email, password);
            if (userController.registerUser(user)) {
                AlertUtils.showSuccess("Success", "Registration successful! Please login.");
                registerStage.close();
            } else {
                statusLabel.setText("Registration failed. Email may already exist.");
            }
        });
        
        Scene scene = new Scene(root, 1200, 800);
        registerStage.setScene(scene);
        registerStage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}