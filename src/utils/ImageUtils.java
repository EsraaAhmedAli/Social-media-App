/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package utils;


import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ImageUtils {
    
    private static final String IMAGE_DIRECTORY = "uploads/profile_pictures/";
    private static final String POST_IMAGE_DIRECTORY = "uploads/post_images/";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp"};
    
    static {
        // Create directories if they don't exist
        new File(IMAGE_DIRECTORY).mkdirs();
        new File(POST_IMAGE_DIRECTORY).mkdirs();
    }
    
    /**
     * Open file chooser for image selection
     */
    public static File chooseImage(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");
        
        // Set extension filter
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
            "Image files", "*.jpg", "*.jpeg", "*.png", "*.gif", "*.bmp");
        fileChooser.getExtensionFilters().add(extFilter);
        
        // Set initial directory
        String userHome = System.getProperty("user.home");
        fileChooser.setInitialDirectory(new File(userHome + "/Pictures"));
        
        return fileChooser.showOpenDialog(stage);
    }
    
    /**
     * Save profile picture
     */
    public static String saveProfilePicture(File sourceFile, int userId) {
        return saveImage(sourceFile, userId, IMAGE_DIRECTORY, "profile_");
    }
    
    /**
     * Save post image
     */
    public static String savePostImage(File sourceFile, int postId) {
        return saveImage(sourceFile, postId, POST_IMAGE_DIRECTORY, "post_");
    }
    
    /**
     * Generic method to save image
     */
    private static String saveImage(File sourceFile, int id, String directory, String prefix) {
        if (sourceFile == null) return null;
        
        // Check file size
        if (sourceFile.length() > MAX_FILE_SIZE) {
            throw new RuntimeException("File too large. Maximum size is 5MB");
        }
        
        // Check file extension
        String fileName = sourceFile.getName().toLowerCase();
        boolean validExtension = false;
        for (String ext : ALLOWED_EXTENSIONS) {
            if (fileName.endsWith(ext)) {
                validExtension = true;
                break;
            }
        }
        
        if (!validExtension) {
            throw new RuntimeException("Invalid file type. Allowed: JPG, PNG, GIF, BMP");
        }
        
        try {
            // Generate new filename
            String extension = fileName.substring(fileName.lastIndexOf("."));
            String newFileName = prefix + id + "_" + System.currentTimeMillis() + extension;
            Path targetPath = Paths.get(directory + newFileName);
            
            // Copy file
            Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            // Return relative path
            return directory + newFileName;
            
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Error saving image: " + e.getMessage());
        }
    }
    
    /**
     * Load image for JavaFX
     */
    public static Image loadImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return getDefaultProfileImage();
        }
        
        try {
            File file = new File(imagePath);
            if (file.exists()) {
                return new Image(file.toURI().toString());
            } else {
                return getDefaultProfileImage();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return getDefaultProfileImage();
        }
    }
    
    /**
     * Load image for ImageView
     */
    public static void setImage(ImageView imageView, String imagePath) {
        Image image = loadImage(imagePath);
        imageView.setImage(image);
    }
    
    /**
     * Get default profile image
     */
    public static Image getDefaultProfileImage() {
        try {
            // Try to load from resources
            InputStream is = ImageUtils.class.getResourceAsStream("/images/default_profile.png");
            if (is != null) {
                return new Image(is);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Return null if no default image found
        return null;
    }
    
    /**
     * Create thumbnail (resize image)
     */
    public static Image createThumbnail(Image originalImage, int width, int height) {
        ImageView imageView = new ImageView(originalImage);
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.setPreserveRatio(true);
        
        return imageView.snapshot(null, null);
    }
    
    /**
     * Convert Image to BufferedImage
     */
    public static BufferedImage toBufferedImage(Image image) {
        return SwingFXUtils.fromFXImage(image, null);
    }
    
    /**
     * Convert BufferedImage to Image
     */
    public static Image toFXImage(BufferedImage bufferedImage) {
        return SwingFXUtils.toFXImage(bufferedImage, null);
    }
    
    /**
     * Delete image file
     */
    public static boolean deleteImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return false;
        }
        
        File file = new File(imagePath);
        if (file.exists()) {
            return file.delete();
        }
        
        return false;
    }
    
    /**
     * Get image dimensions
     */
    public static String getImageDimensions(String imagePath) {
        try {
            File file = new File(imagePath);
            if (file.exists()) {
                BufferedImage bufferedImage = ImageIO.read(file);
                if (bufferedImage != null) {
                    return bufferedImage.getWidth() + "x" + bufferedImage.getHeight();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return "Unknown";
    }
}