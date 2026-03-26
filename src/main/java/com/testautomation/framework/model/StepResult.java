package com.testautomation.framework.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StepResult {
    private TestStep step;
    private boolean success;
    private int statusCode;
    private String request;
    private String response;
    private String responseHeaders;
    private long executionTime;
    private String errorMessage;
    private LocalDateTime timestamp;
    private String fullUrl;

    public StepResult(TestStep step) {
        this.step = step;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public TestStep getStep() { return step; }
    public void setStep(TestStep step) { this.step = step; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }

    public String getRequest() { return request; }
    public void setRequest(String request) { this.request = request; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public String getResponseHeaders() { return responseHeaders; }
    public void setResponseHeaders(String responseHeaders) { this.responseHeaders = responseHeaders; }

    public long getExecutionTime() { return executionTime; }
    public void setExecutionTime(long executionTime) { this.executionTime = executionTime; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getFullUrl() { return fullUrl; }
    public void setFullUrl(String fullUrl) { this.fullUrl = fullUrl; }

    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getStatusClass() {
        return success ? "success" : "fail";
    }
}
