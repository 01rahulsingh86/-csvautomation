package com.testautomation.framework;

import com.testautomation.framework.engine.TestExecutor;
import com.testautomation.framework.model.StepResult;

import java.io.File;
import java.util.List;

public class Main {
    
    public static void main(String[] args) {
        try {
            // Configuration
            String baseUrl = System.getProperty("base.url", "https://reqres.in"); // Default to reqres.in for testing
            String csvFilePath = "src/main/resources/flows/flow_checkout.csv";
            String reportPath = "src/main/resources/reports/test_report.html";
            
            // Create reports directory if it doesn't exist
            File reportsDir = new File("src/main/resources/reports");
            if (!reportsDir.exists()) {
                reportsDir.mkdirs();
            }
            
            System.out.println("🎯 CSV-Driven API Testing Framework");
            System.out.println("=====================================");
            System.out.println("🌐 Base URL: " + baseUrl);
            System.out.println("📁 CSV File: " + csvFilePath);
            System.out.println("📊 Report Path: " + reportPath);
            System.out.println();
            
            // Initialize executor
            TestExecutor executor = new TestExecutor(baseUrl);
            
            // Execute the test flow
            List<StepResult> results = executor.executeFlow(csvFilePath);
            
            // Print final context
            System.out.println();
            executor.printContext();
            
            // Generate HTML report
            executor.generateReport(results, reportPath);
            
            // Print summary
            System.out.println();
            System.out.println("📈 Execution Summary");
            System.out.println("===================");
            long passed = results.stream().filter(StepResult::isSuccess).count();
            long failed = results.stream().filter(r -> !r.isSuccess()).count();
            long total = results.size();
            
            System.out.println("Total Steps: " + total);
            System.out.println("✅ Passed: " + passed);
            System.out.println("❌ Failed: " + failed);
            System.out.println("📊 Success Rate: " + String.format("%.1f%%", (double) passed / total * 100));
            
            if (failed > 0) {
                System.out.println();
                System.out.println("❌ Failed Steps:");
                results.stream()
                        .filter(r -> !r.isSuccess())
                        .forEach(r -> System.out.println("   - Step " + r.getStep().getStep() + ": " + r.getStep().getApiName() + " (" + r.getErrorMessage() + ")"));
            }
            
            System.out.println();
            System.out.println("🎉 Test execution completed!");
            
        } catch (Exception e) {
            System.err.println("💥 Fatal error during test execution: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
