/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package utils;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {
    
    private static final DateTimeFormatter DEFAULT_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private static final DateTimeFormatter DATE_ONLY_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private static final DateTimeFormatter TIME_ONLY_FORMATTER = 
        DateTimeFormatter.ofPattern("HH:mm:ss");
    
    private static final DateTimeFormatter FRIENDLY_FORMATTER = 
        DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm a");
    
    /**
     * Format date to default format
     */
    public static String formatDefault(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DEFAULT_FORMATTER);
    }
    
    /**
     * Format date to friendly format (e.g., "January 15, 2024 at 3:30 PM")
     */
    public static String formatFriendly(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(FRIENDLY_FORMATTER);
    }
    
    /**
     * Get relative time (e.g., "5 minutes ago", "2 hours ago", "yesterday")
     */
    public static String getRelativeTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        
        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(dateTime, now);
        long hours = ChronoUnit.HOURS.between(dateTime, now);
        long days = ChronoUnit.DAYS.between(dateTime, now);
        
        if (minutes < 1) {
            return "Just now";
        } else if (minutes < 60) {
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        } else if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        } else if (days < 7) {
            return days + (days == 1 ? " day ago" : " days ago");
        } else if (days < 30) {
            long weeks = days / 7;
            return weeks + (weeks == 1 ? " week ago" : " weeks ago");
        } else if (days < 365) {
            long months = days / 30;
            return months + (months == 1 ? " month ago" : " months ago");
        } else {
            long years = days / 365;
            return years + (years == 1 ? " year ago" : " years ago");
        }
    }
    
    /**
     * Check if date is today
     */
    public static boolean isToday(LocalDateTime dateTime) {
        if (dateTime == null) return false;
        LocalDateTime now = LocalDateTime.now();
        return dateTime.toLocalDate().equals(now.toLocalDate());
    }
    
    /**
     * Check if date is yesterday
     */
    public static boolean isYesterday(LocalDateTime dateTime) {
        if (dateTime == null) return false;
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        return dateTime.toLocalDate().equals(yesterday.toLocalDate());
    }
    
    /**
     * Parse string to LocalDateTime
     */
    public static LocalDateTime parse(String dateString) {
        if (dateString == null || dateString.isEmpty()) return null;
        
        try {
            return LocalDateTime.parse(dateString, DEFAULT_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Get time of day greeting
     */
    public static String getGreeting() {
        int hour = LocalDateTime.now().getHour();
        
        if (hour >= 5 && hour < 12) {
            return "Good morning";
        } else if (hour >= 12 && hour < 17) {
            return "Good afternoon";
        } else if (hour >= 17 && hour < 21) {
            return "Good evening";
        } else {
            return "Good night";
        }
    }
}
