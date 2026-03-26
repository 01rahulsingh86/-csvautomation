package com.testautomation.framework.util;

import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;

import java.util.HashMap;
import java.util.Map;

public class ContextManager {
    
    private final Map<String, Object> context;
    
    public ContextManager() {
        this.context = new HashMap<>();
    }
    
    public ContextManager(Map<String, Object> initialContext) {
        this.context = new HashMap<>(initialContext);
    }
    
    public void setVariable(String name, Object value) {
        context.put(name, value);
    }
    
    public Object getVariable(String name) {
        return context.get(name);
    }
    
    public boolean hasVariable(String name) {
        return context.containsKey(name);
    }
    
    public void extractVariables(String extractExpression, String responseBody) {
        if (extractExpression == null || extractExpression.trim().isEmpty()) {
            return;
        }
        
        String[] extractions = extractExpression.split(";");
        for (String extraction : extractions) {
            extraction = extraction.trim();
            if (extraction.isEmpty()) {
                continue;
            }
            
            String[] parts = extraction.split(":", 2);
            if (parts.length != 2) {
                continue;
            }
            
            String variableName = parts[0].trim();
            String jsonPath = parts[1].trim();
            
            try {
                Object value = JsonPath.read(responseBody, jsonPath);
                if (value != null) {
                    context.put(variableName, value);
                    System.out.println("Extracted: " + variableName + " = " + value);
                }
            } catch (PathNotFoundException e) {
                System.err.println("Failed to extract variable " + variableName + " from path: " + jsonPath);
            } catch (Exception e) {
                System.err.println("Error extracting variable " + variableName + ": " + e.getMessage());
            }
        }
    }
    
    public Map<String, Object> getContext() {
        return new HashMap<>(context);
    }
    
    public void clear() {
        context.clear();
    }
    
    public void printContext() {
        System.out.println("=== Current Context ===");
        for (Map.Entry<String, Object> entry : context.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue());
        }
        System.out.println("=======================");
    }
}
