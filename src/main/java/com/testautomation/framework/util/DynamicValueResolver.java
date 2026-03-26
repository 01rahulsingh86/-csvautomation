package com.testautomation.framework.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DynamicValueResolver {
    
    private static final Random random = new Random();
    
    // Patterns for dynamic functions
    private static final Pattern UUID_PATTERN = Pattern.compile("\\{\\{uuid\\(\\)\\}\\}");
    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile("\\{\\{timestamp\\(\\)\\}\\}");
    private static final Pattern DATE_PATTERN = Pattern.compile("\\{\\{date\\(([^}]+)\\)\\}\\}");
    private static final Pattern RANDOM_INT_PATTERN = Pattern.compile("\\{\\{randomInt\\(([^,]+),([^)]+)\\)\\}\\}");
    private static final Pattern RANDOM_STRING_PATTERN = Pattern.compile("\\{\\{randomString\\(([^)]+)\\)\\}\\}");
    private static final Pattern RANDOM_EMAIL_PATTERN = Pattern.compile("\\{\\{randomEmail\\(\\)\\}\\}");
    
    public static String resolveDynamicValues(String input) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }
        
        String result = input;
        
        // UUID generation
        result = UUID_PATTERN.matcher(result).replaceAll(UUID.randomUUID().toString());
        
        // Timestamp generation
        result = TIMESTAMP_PATTERN.matcher(result).replaceAll(String.valueOf(System.currentTimeMillis()));
        
        // Date generation with format
        Matcher dateMatcher = DATE_PATTERN.matcher(result);
        while (dateMatcher.find()) {
            String format = dateMatcher.group(1);
            String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern(format));
            result = dateMatcher.replaceFirst(formattedDate);
            dateMatcher.reset(result);
        }
        
        // Random integer generation
        Matcher randomIntMatcher = RANDOM_INT_PATTERN.matcher(result);
        while (randomIntMatcher.find()) {
            String minStr = randomIntMatcher.group(1).trim();
            String maxStr = randomIntMatcher.group(2).trim();
            try {
                int min = Integer.parseInt(minStr);
                int max = Integer.parseInt(maxStr);
                int randomValue = random.nextInt(max - min + 1) + min;
                result = randomIntMatcher.replaceFirst(String.valueOf(randomValue));
                randomIntMatcher.reset(result);
            } catch (NumberFormatException e) {
                // Keep original if parsing fails
            }
        }
        
        // Random string generation
        Matcher randomStringMatcher = RANDOM_STRING_PATTERN.matcher(result);
        while (randomStringMatcher.find()) {
            String lengthStr = randomStringMatcher.group(1).trim();
            try {
                int length = Integer.parseInt(lengthStr);
                String randomString = generateRandomString(length);
                result = randomStringMatcher.replaceFirst(randomString);
                randomStringMatcher.reset(result);
            } catch (NumberFormatException e) {
                // Keep original if parsing fails
            }
        }
        
        // Random email generation
        result = RANDOM_EMAIL_PATTERN.matcher(result).replaceAll(generateRandomEmail());
        
        return result;
    }
    
    private static String generateRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    private static String generateRandomEmail() {
        String[] domains = {"gmail.com", "yahoo.com", "hotmail.com", "outlook.com", "test.com"};
        String username = generateRandomString(8).toLowerCase();
        String domain = domains[random.nextInt(domains.length)];
        return username + "@" + domain;
    }
}
