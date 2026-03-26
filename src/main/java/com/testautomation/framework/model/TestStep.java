package com.testautomation.framework.model;

import java.util.Map;

public class TestStep {
    private int step;
    private String apiName;
    private String method;
    private String url;
    private String headers;
    private String bodyFile;
    private String overrides;
    private String extract;
    private String assertions;
    private String dependsOn;
    private int retryCount;
    private String condition;

    public TestStep() {}

    public TestStep(int step, String apiName, String method, String url, String headers, 
                   String bodyFile, String overrides, String extract, String assertions) {
        this.step = step;
        this.apiName = apiName;
        this.method = method;
        this.url = url;
        this.headers = headers;
        this.bodyFile = bodyFile;
        this.overrides = overrides;
        this.extract = extract;
        this.assertions = assertions;
    }

    // Getters and Setters
    public int getStep() { return step; }
    public void setStep(int step) { this.step = step; }

    public String getApiName() { return apiName; }
    public void setApiName(String apiName) { this.apiName = apiName; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getHeaders() { return headers; }
    public void setHeaders(String headers) { this.headers = headers; }

    public String getBodyFile() { return bodyFile; }
    public void setBodyFile(String bodyFile) { this.bodyFile = bodyFile; }

    public String getOverrides() { return overrides; }
    public void setOverrides(String overrides) { this.overrides = overrides; }

    public String getExtract() { return extract; }
    public void setExtract(String extract) { this.extract = extract; }

    public String getAssertions() { return assertions; }
    public void setAssertions(String assertions) { this.assertions = assertions; }

    public String getDependsOn() { return dependsOn; }
    public void setDependsOn(String dependsOn) { this.dependsOn = dependsOn; }

    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    @Override
    public String toString() {
        return "TestStep{" +
                "step=" + step +
                ", apiName='" + apiName + '\'' +
                ", method='" + method + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
