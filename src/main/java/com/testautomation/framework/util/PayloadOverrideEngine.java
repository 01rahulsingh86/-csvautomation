package com.testautomation.framework.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;

import java.io.IOException;
import java.util.Map;

public class PayloadOverrideEngine {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    public static String applyOverrides(String originalJson, String overrides, Map<String, Object> context) 
            throws IOException {
        if (originalJson == null || originalJson.trim().isEmpty()) {
            return originalJson;
        }
        
        if (overrides == null || overrides.trim().isEmpty()) {
            return originalJson;
        }
        
        // Parse the original JSON
        JsonNode jsonNode = objectMapper.readTree(originalJson);
        DocumentContext documentContext = JsonPath.parse(originalJson);
        
        // Apply each override
        String[] overridePairs = overrides.split(";");
        for (String pair : overridePairs) {
            pair = pair.trim();
            if (pair.isEmpty()) {
                continue;
            }
            
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length != 2) {
                continue;
            }
            
            String path = keyValue[0].trim();
            String value = keyValue[1].trim();
            
            // Resolve variables and dynamic values in the override value
            value = VariableResolver.resolveVariables(value, context);
            value = DynamicValueResolver.resolveDynamicValues(value);
            
            // Apply the override using JSON Path
            try {
                // Convert value to appropriate type
                Object convertedValue = convertValue(value);
                documentContext.set(path, convertedValue);
            } catch (PathNotFoundException e) {
                // If path doesn't exist, we could create it, but for now skip
                System.err.println("Path not found: " + path + " in JSON: " + originalJson);
            }
        }
        
        return documentContext.jsonString();
    }
    
    private static Object convertValue(String value) {
        // Try to parse as JSON first
        try {
            return objectMapper.readTree(value);
        } catch (Exception e) {
            // If not valid JSON, try to parse as number
            try {
                if (value.contains(".")) {
                    return Double.parseDouble(value);
                } else {
                    return Long.parseLong(value);
                }
            } catch (NumberFormatException ne) {
                // Try boolean
                if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
                    return Boolean.parseBoolean(value);
                }
                // Default to string
                return value;
            }
        }
    }
    
    public static String loadPayloadFromFile(String filePath, Map<String, Object> context) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            return null;
        }
        
        String content = java.nio.file.Files.readString(java.nio.file.Paths.get(filePath));
        content = VariableResolver.resolveVariables(content, context);
        content = DynamicValueResolver.resolveDynamicValues(content);
        
        return content;
    }
}
