package com.testautomation.framework.util;

import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;

import java.util.ArrayList;
import java.util.List;

public class AssertionEngine {
    
    public static class AssertionResult {
        private final boolean passed;
        private final String message;
        private final String assertion;
        
        public AssertionResult(boolean passed, String message, String assertion) {
            this.passed = passed;
            this.message = message;
            this.assertion = assertion;
        }
        
        public boolean isPassed() { return passed; }
        public String getMessage() { return message; }
        public String getAssertion() { return assertion; }
    }
    
    public static List<AssertionResult> validateAssertions(String assertions, int statusCode, String responseBody) {
        List<AssertionResult> results = new ArrayList<>();
        
        if (assertions == null || assertions.trim().isEmpty()) {
            return results;
        }
        
        String[] assertionList = assertions.split(";");
        for (String assertion : assertionList) {
            assertion = assertion.trim();
            if (assertion.isEmpty()) {
                continue;
            }
            
            AssertionResult result = validateSingleAssertion(assertion, statusCode, responseBody);
            results.add(result);
        }
        
        return results;
    }
    
    private static AssertionResult validateSingleAssertion(String assertion, int statusCode, String responseBody) {
        try {
            if (assertion.startsWith("status:")) {
                return validateStatus(assertion, statusCode);
            } else if (assertion.contains(":") && !assertion.startsWith("status:")) {
                return validateResponseField(assertion, responseBody);
            } else {
                return new AssertionResult(false, "Invalid assertion format: " + assertion, assertion);
            }
        } catch (Exception e) {
            return new AssertionResult(false, "Error validating assertion: " + e.getMessage(), assertion);
        }
    }
    
    private static AssertionResult validateStatus(String assertion, int actualStatus) {
        String[] parts = assertion.split(":", 2);
        if (parts.length != 2) {
            return new AssertionResult(false, "Invalid status assertion format", assertion);
        }
        
        try {
            int expectedStatus = Integer.parseInt(parts[1].trim());
            boolean passed = actualStatus == expectedStatus;
            String message = passed ? 
                "Status code matches: " + actualStatus : 
                "Expected status " + expectedStatus + " but got " + actualStatus;
            
            return new AssertionResult(passed, message, assertion);
        } catch (NumberFormatException e) {
            return new AssertionResult(false, "Invalid status code: " + parts[1], assertion);
        }
    }
    
    private static AssertionResult validateResponseField(String assertion, String responseBody) {
        String[] parts = assertion.split(":", 2);
        if (parts.length != 2) {
            return new AssertionResult(false, "Invalid field assertion format", assertion);
        }
        
        String fieldPath = parts[0].trim();
        String expectedValue = parts[1].trim();
        
        try {
            Object actualValue = JsonPath.read(responseBody, fieldPath);
            
            if (expectedValue.equals("not_null")) {
                boolean passed = actualValue != null;
                String message = passed ? 
                    "Field " + fieldPath + " is not null" : 
                    "Field " + fieldPath + " is null";
                return new AssertionResult(passed, message, assertion);
            } else if (expectedValue.startsWith("contains:")) {
                String containsValue = expectedValue.substring("contains:".length());
                String actualStr = actualValue != null ? actualValue.toString() : "";
                boolean passed = actualStr.contains(containsValue);
                String message = passed ? 
                    "Field " + fieldPath + " contains '" + containsValue + "'" : 
                    "Field " + fieldPath + " does not contain '" + containsValue + "'";
                return new AssertionResult(passed, message, assertion);
            } else if (expectedValue.startsWith("regex:")) {
                String regex = expectedValue.substring("regex:".length());
                String actualStr = actualValue != null ? actualValue.toString() : "";
                boolean passed = actualStr.matches(regex);
                String message = passed ? 
                    "Field " + fieldPath + " matches regex '" + regex + "'" : 
                    "Field " + fieldPath + " does not match regex '" + regex + "'";
                return new AssertionResult(passed, message, assertion);
            } else {
                // Exact match
                String actualStr = actualValue != null ? actualValue.toString() : "";
                boolean passed = actualStr.equals(expectedValue);
                String message = passed ? 
                    "Field " + fieldPath + " equals '" + expectedValue + "'" : 
                    "Expected '" + expectedValue + "' but got '" + actualStr + "'";
                return new AssertionResult(passed, message, assertion);
            }
        } catch (PathNotFoundException e) {
            return new AssertionResult(false, "Field not found: " + fieldPath, assertion);
        } catch (Exception e) {
            return new AssertionResult(false, "Error validating field: " + e.getMessage(), assertion);
        }
    }
}
