/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package utils;


import java.util.regex.Pattern;

public class ValidationUtils {
    
    // Email pattern
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    // Name pattern (letters, spaces, hyphens, apostrophes)
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[A-Za-z\\s'-]+$");
    
    // Username pattern (alphanumeric and underscore, 3-20 chars)
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    
    // Phone pattern (Egyptian numbers)
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^(01)[0-9]{9}$");
    
    /**
     * Validate email
     */
    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return new ValidationResult(false, "Email is required");
        }
        
        email = email.trim();
        
        if (email.length() > 100) {
            return new ValidationResult(false, "Email must be less than 100 characters");
        }
        
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return new ValidationResult(false, "Invalid email format");
        }
        
        return new ValidationResult(true, "Email is valid");
    }
    
    /**
     * Validate name
     */
    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ValidationResult(false, "Name is required");
        }
        
        name = name.trim();
        
        if (name.length() < 2) {
            return new ValidationResult(false, "Name must be at least 2 characters");
        }
        
        if (name.length() > 50) {
            return new ValidationResult(false, "Name must be less than 50 characters");
        }
        
        if (!NAME_PATTERN.matcher(name).matches()) {
            return new ValidationResult(false, "Name can only contain letters, spaces, hyphens, and apostrophes");
        }
        
        return new ValidationResult(true, "Name is valid");
    }
    
    /**
     * Validate username
     */
    public static ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return new ValidationResult(false, "Username is required");
        }
        
        username = username.trim();
        
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return new ValidationResult(false, "Username must be 3-20 characters and can only contain letters, numbers, and underscores");
        }
        
        return new ValidationResult(true, "Username is valid");
    }
    
    /**
     * Validate password
     */
    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return new ValidationResult(false, "Password is required");
        }
        
        String strengthMessage = PasswordUtils.getPasswordStrengthMessage(password);
        if (!strengthMessage.equals("Password is strong")) {
            return new ValidationResult(false, strengthMessage);
        }
        
        return new ValidationResult(true, "Password is strong");
    }
    
    /**
     * Validate password confirmation
     */
    public static ValidationResult validatePasswordConfirmation(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            return new ValidationResult(false, "Passwords do not match");
        }
        
        return new ValidationResult(true, "Passwords match");
    }
    
    /**
     * Validate phone number
     */
    public static ValidationResult validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return new ValidationResult(true, ""); // Phone is optional
        }
        
        phone = phone.trim().replaceAll("\\s+", "");
        
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return new ValidationResult(false, "Invalid Egyptian phone number (should start with 01 and be 11 digits)");
        }
        
        return new ValidationResult(true, "Phone is valid");
    }
    
    /**
     * Validate bio
     */
    public static ValidationResult validateBio(String bio) {
        if (bio == null || bio.isEmpty()) {
            return new ValidationResult(true, ""); // Bio is optional
        }
        
        if (bio.length() > 500) {
            return new ValidationResult(false, "Bio must be less than 500 characters");
        }
        
        return new ValidationResult(true, "Bio is valid");
    }
    
    /**
     * Validate post content
     */
    public static ValidationResult validatePostContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return new ValidationResult(false, "Post content cannot be empty");
        }
        
        content = content.trim();
        
        if (content.length() > 5000) {
            return new ValidationResult(false, "Post must be less than 5000 characters");
        }
        
        return new ValidationResult(true, "Post content is valid");
    }
    
    /**
     * Validate comment content
     */
    public static ValidationResult validateCommentContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return new ValidationResult(false, "Comment cannot be empty");
        }
        
        content = content.trim();
        
        if (content.length() > 1000) {
            return new ValidationResult(false, "Comment must be less than 1000 characters");
        }
        
        return new ValidationResult(true, "Comment is valid");
    }
    
    /**
     * Validate age
     */
    public static ValidationResult validateAge(int age) {
        if (age < 13) {
            return new ValidationResult(false, "You must be at least 13 years old");
        }
        
        if (age > 120) {
            return new ValidationResult(false, "Please enter a valid age");
        }
        
        return new ValidationResult(true, "Age is valid");
    }
    
    /**
     * Validate URL
     */
    public static boolean isValidURL(String url) {
        if (url == null || url.isEmpty()) {
            return true; // Optional field
        }
        
        try {
            new java.net.URL(url).toURI();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if string contains profanity (basic check)
     */
    public static boolean containsProfanity(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        
        String lowerText = text.toLowerCase();
        String[] profaneWords = {"badword1", "badword2"}; // Add actual profane words
        
        for (String word : profaneWords) {
            if (lowerText.contains(word)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Inner class for validation result
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        
        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getMessage() {
            return message;
        }
        
        @Override
        public String toString() {
            return message;
        }
    }
}