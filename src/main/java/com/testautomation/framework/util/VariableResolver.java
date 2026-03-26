package com.testautomation.framework.util;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VariableResolver {
    
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");
    
    public static String resolveVariables(String input, Map<String, Object> context) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }
        
        if (context == null || context.isEmpty()) {
            return input;
        }
        
        String result = input;
        Matcher matcher = VARIABLE_PATTERN.matcher(result);
        
        while (matcher.find()) {
            String variableName = matcher.group(1).trim();
            Object variableValue = context.get(variableName);
            
            if (variableValue != null) {
                result = matcher.replaceFirst(variableValue.toString());
                matcher.reset(result);
            } else {
                // Keep the original variable if not found in context
                System.err.println("Variable not found in context: " + variableName);
            }
        }
        
        return result;
    }
}
