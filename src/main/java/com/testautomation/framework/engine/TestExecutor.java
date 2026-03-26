package com.testautomation.framework.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testautomation.framework.model.StepResult;
import com.testautomation.framework.model.TestStep;
import com.testautomation.framework.parser.CsvParser;
import com.testautomation.framework.report.HtmlReportGenerator;
import com.testautomation.framework.util.*;
import okhttp3.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class TestExecutor {
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final ContextManager contextManager;
    private final String baseUrl;
    
    public TestExecutor(String baseUrl) {
        this.baseUrl = baseUrl != null ? baseUrl : "https://api.example.com";
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
        this.contextManager = new ContextManager();
    }
    
    public List<StepResult> executeFlow(String csvFilePath) throws Exception {
        List<TestStep> steps = CsvParser.parseCsv(csvFilePath);
        List<StepResult> results = new ArrayList<>();
        
        System.out.println("🚀 Starting API test execution with " + steps.size() + " steps");
        System.out.println("📊 Base URL: " + baseUrl);
        System.out.println("=" .repeat(50));
        
        for (TestStep step : steps) {
            StepResult result = executeStep(step);
            results.add(result);
            
            if (!result.isSuccess() && step.getRetryCount() > 0) {
                System.out.println("🔄 Step failed, retrying " + step.getRetryCount() + " times...");
                boolean success = false;
                
                for (int attempt = 1; attempt <= step.getRetryCount(); attempt++) {
                    System.out.println("🔄 Retry attempt " + attempt + " for step: " + step.getApiName());
                    StepResult retryResult = executeStep(step);
                    
                    if (retryResult.isSuccess()) {
                        success = true;
                        results.set(results.size() - 1, retryResult);
                        break;
                    }
                    
                    // Wait before retry
                    try {
                        Thread.sleep(1000 * attempt); // Exponential backoff
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                
                if (!success) {
                    System.err.println("❌ Step failed after all retries: " + step.getApiName());
                    // Continue execution or break based on your strategy
                }
            }
        }
        
        return results;
    }
    
    private StepResult executeStep(TestStep step) {
        StepResult result = new StepResult(step);
        long startTime = System.currentTimeMillis();
        
        try {
            System.out.println("🔧 Executing Step " + step.getStep() + ": " + step.getApiName() + " (" + step.getMethod() + " " + step.getUrl() + ")");
            
            // Check condition if present
            if (step.getCondition() != null && !step.getCondition().trim().isEmpty()) {
                String resolvedCondition = VariableResolver.resolveVariables(step.getCondition(), contextManager.getContext());
                if (!evaluateCondition(resolvedCondition)) {
                    System.out.println("⏭️  Skipping step due to condition: " + step.getCondition());
                    result.setSuccess(true);
                    result.setStatusCode(0);
                    result.setExecutionTime(System.currentTimeMillis() - startTime);
                    return result;
                }
            }
            
            // Prepare request
            String url = baseUrl + VariableResolver.resolveVariables(step.getUrl(), contextManager.getContext());
            String resolvedHeaders = VariableResolver.resolveVariables(step.getHeaders(), contextManager.getContext());
            
            // Store the full URL in the result
            result.setFullUrl(url);
            
            // Build request body
            String requestBody = null;
            if (step.getBodyFile() != null && !step.getBodyFile().trim().isEmpty()) {
                requestBody = PayloadOverrideEngine.loadPayloadFromFile(step.getBodyFile(), contextManager.getContext());
                
                if (step.getOverrides() != null && !step.getOverrides().trim().isEmpty()) {
                    requestBody = PayloadOverrideEngine.applyOverrides(requestBody, step.getOverrides(), contextManager.getContext());
                }
            }
            
            // Create request
            Request.Builder requestBuilder = new Request.Builder()
                    .url(url);
            
            // Set method
            switch (step.getMethod().toUpperCase()) {
                case "GET":
                    requestBuilder.get();
                    break;
                case "POST":
                    requestBuilder.post(requestBody != null ? 
                            RequestBody.create(requestBody, MediaType.get("application/json")) : 
                            RequestBody.create("", null));
                    break;
                case "PUT":
                    requestBuilder.put(requestBody != null ? 
                            RequestBody.create(requestBody, MediaType.get("application/json")) : 
                            RequestBody.create("", null));
                    break;
                case "DELETE":
                    requestBuilder.delete(requestBody != null ? 
                            RequestBody.create(requestBody, MediaType.get("application/json")) : 
                            null);
                    break;
                case "PATCH":
                    requestBuilder.patch(requestBody != null ? 
                            RequestBody.create(requestBody, MediaType.get("application/json")) : 
                            RequestBody.create("", null));
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported HTTP method: " + step.getMethod());
            }
            
            // Add headers
            if (resolvedHeaders != null && !resolvedHeaders.trim().isEmpty()) {
                String[] headerPairs = resolvedHeaders.split(";");
                for (String pair : headerPairs) {
                    pair = pair.trim();
                    if (pair.contains(":")) {
                        String[] parts = pair.split(":", 2);
                        requestBuilder.addHeader(parts[0].trim(), parts[1].trim());
                    }
                }
            }
            
            Request request = requestBuilder.build();
            
            // Execute request
            try (Response response = httpClient.newCall(request).execute()) {
                long endTime = System.currentTimeMillis();
                
                String responseBody = response.body() != null ? response.body().string() : "";
                String responseHeaders = response.headers().toString();
                
                result.setRequest(requestBody != null ? requestBody : "No body");
                result.setResponse(responseBody);
                result.setResponseHeaders(responseHeaders);
                result.setStatusCode(response.code());
                result.setExecutionTime(endTime - startTime);
                
                // Extract variables
                if (step.getExtract() != null && !step.getExtract().trim().isEmpty()) {
                    contextManager.extractVariables(step.getExtract(), responseBody);
                }
                
                // Validate assertions
                List<AssertionEngine.AssertionResult> assertionResults = 
                        AssertionEngine.validateAssertions(step.getAssertions(), response.code(), responseBody);
                
                boolean allAssertionsPassed = assertionResults.stream().allMatch(AssertionEngine.AssertionResult::isPassed);
                
                if (!allAssertionsPassed) {
                    StringBuilder errorMessages = new StringBuilder();
                    for (AssertionEngine.AssertionResult assertionResult : assertionResults) {
                        if (!assertionResult.isPassed()) {
                            errorMessages.append("❌ ").append(assertionResult.getMessage()).append("\\n");
                        }
                    }
                    result.setErrorMessage(errorMessages.toString());
                }
                
                result.setSuccess(allAssertionsPassed && response.isSuccessful());
                
                System.out.println((result.isSuccess() ? "✅" : "❌") + " Step " + step.getStep() + " completed in " + result.getExecutionTime() + "ms (Status: " + response.code() + ")");
                
                if (!result.isSuccess()) {
                    System.out.println("   Error: " + result.getErrorMessage());
                }
                
            }
            
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            result.setSuccess(false);
            result.setExecutionTime(endTime - startTime);
            result.setErrorMessage("Execution error: " + e.getMessage());
            
            System.err.println("❌ Step " + step.getStep() + " failed with error: " + e.getMessage());
        }
        
        return result;
    }
    
    private boolean evaluateCondition(String condition) {
        // Simple condition evaluation
        // Supports basic conditions like "token != null", "retryCount < 3", etc.
        try {
            // Remove spaces for easier parsing
            condition = condition.trim();
            
            if (condition.contains("!=")) {
                String[] parts = condition.split("!=", 2);
                String varName = parts[0].trim();
                String expectedValue = parts[1].trim().replace("\"", "").replace("'", "");
                
                Object actualValue = contextManager.getVariable(varName);
                if (actualValue == null) {
                    return "null".equals(expectedValue);
                }
                return !actualValue.toString().equals(expectedValue);
            } else if (condition.contains("==")) {
                String[] parts = condition.split("==", 2);
                String varName = parts[0].trim();
                String expectedValue = parts[1].trim().replace("\"", "").replace("'", "");
                
                Object actualValue = contextManager.getVariable(varName);
                if (actualValue == null) {
                    return "null".equals(expectedValue);
                }
                return actualValue.toString().equals(expectedValue);
            } else if (condition.contains(">")) {
                String[] parts = condition.split(">", 2);
                String varName = parts[0].trim();
                int expectedValue = Integer.parseInt(parts[1].trim());
                
                Object actualValue = contextManager.getVariable(varName);
                if (actualValue instanceof Number) {
                    return ((Number) actualValue).intValue() > expectedValue;
                }
            } else if (condition.contains("<")) {
                String[] parts = condition.split("<", 2);
                String varName = parts[0].trim();
                int expectedValue = Integer.parseInt(parts[1].trim());
                
                Object actualValue = contextManager.getVariable(varName);
                if (actualValue instanceof Number) {
                    return ((Number) actualValue).intValue() < expectedValue;
                }
            }
            
            // Default to true if condition can't be evaluated
            return true;
            
        } catch (Exception e) {
            System.err.println("Error evaluating condition '" + condition + "': " + e.getMessage());
            return true; // Default to true to avoid blocking execution
        }
    }
    
    public void generateReport(List<StepResult> results, String reportPath) throws IOException {
        String timestamp = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fullReportPath = reportPath.replace(".html", "_" + timestamp + ".html");
        
        HtmlReportGenerator.generateReport(results, fullReportPath);
        System.out.println("📊 HTML report generated: " + fullReportPath);
    }
    
    public void printContext() {
        contextManager.printContext();
    }
}
