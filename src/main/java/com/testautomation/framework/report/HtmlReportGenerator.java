package com.testautomation.framework.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.testautomation.framework.model.StepResult;
import com.testautomation.framework.util.AssertionEngine;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HtmlReportGenerator {
    
    private static final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    
    public static void generateReport(List<StepResult> results, String reportPath) throws IOException {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"en\">\n");
        html.append("<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("    <title>API Test Execution Report</title>\n");
        html.append("    <style>\n");
        html.append(getReportStyles());
        html.append("    </style>\n");
        html.append("    <script>\n");
        html.append(getReportScript());
        html.append("    </script>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        
        html.append("    <div class=\"container\">\n");
        html.append("        <header>\n");
        html.append("            <h1>🚀 API Test Execution Report</h1>\n");
        html.append("            <div class=\"summary\">\n");
        html.append("                <div class=\"summary-item\">\n");
        html.append("                    <span class=\"label\">Generated:</span>\n");
        html.append("                    <span class=\"value\">").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("</span>\n");
        html.append("                </div>\n");
        html.append("                <div class=\"summary-item\">\n");
        html.append("                    <span class=\"label\">Total Steps:</span>\n");
        html.append("                    <span class=\"value\">").append(results.size()).append("</span>\n");
        html.append("                </div>\n");
        html.append("                <div class=\"summary-item\">\n");
        html.append("                    <span class=\"label\">Passed:</span>\n");
        html.append("                    <span class=\"value success\">").append(countPassed(results)).append("</span>\n");
        html.append("                </div>\n");
        html.append("                <div class=\"summary-item\">\n");
        html.append("                    <span class=\"label\">Failed:</span>\n");
        html.append("                    <span class=\"value fail\">").append(countFailed(results)).append("</span>\n");
        html.append("                </div>\n");
        html.append("            </div>\n");
        html.append("        </header>\n");
        
        html.append("            <div class=\"test-table\">\n");
        html.append("                <div class=\"table-header\">\n");
        html.append("                    <div class=\"header-cell\">Sno</div>\n");
        html.append("                    <div class=\"header-cell\">Test Case</div>\n");
        html.append("                    <div class=\"header-cell\">Request(Collapsed)</div>\n");
        html.append("                    <div class=\"header-cell\">Response(Collapsed)</div>\n");
        html.append("                    <div class=\"header-cell\">Status</div>\n");
        html.append("                </div>\n");
        
        for (StepResult result : results) {
            html.append(generateStepHtml(result));
        }
        
        html.append("        </main>\n");
        html.append("    </div>\n");
        html.append("</body>\n");
        html.append("</html>");
        
        try (FileWriter writer = new FileWriter(reportPath)) {
            writer.write(html.toString());
        }
    }
    
    private static String generateStepHtml(StepResult result) {
        StringBuilder html = new StringBuilder();
        
        html.append("                <div class=\"table-row ").append(result.getStatusClass()).append("\" data-status=\"").append(result.getStatusClass()).append("\">\n");
        
        // Sno Column
        html.append("                    <div class=\"table-cell sno-cell\">\n");
        html.append("                        <div class=\"sno\">").append(result.getStep().getStep()).append("</div>\n");
        html.append("                    </div>\n");
        
        // Test Case Column
        html.append("                    <div class=\"table-cell testcase-cell\">\n");
        html.append("                        <div class=\"testcase-name\">").append(result.getStep().getApiName()).append("</div>\n");
        html.append("                        <div class=\"testcase-details\">\n");
        html.append("                            <div class=\"detail-item\"><strong>Method:</strong> ").append(result.getStep().getMethod()).append("</div>\n");
        html.append("                            <div class=\"detail-item\"><strong>Full URL:</strong> ").append(result.getFullUrl() != null ? result.getFullUrl() : "N/A").append("</div>\n");
        html.append("                            <div class=\"detail-item\"><strong>Time:</strong> ").append(result.getExecutionTime()).append("ms</div>\n");
        html.append("                        </div>\n");
        html.append("                    </div>\n");
        
        // Request Column (Collapsed)
        html.append("                    <div class=\"table-cell request-cell\">\n");
        html.append("                        <details>\n");
        html.append("                            <summary class=\"toggle-summary\">Request Details</summary>\n");
        html.append("                            <div class=\"request-content\">\n");
        if (result.getStep().getHeaders() != null && !result.getStep().getHeaders().trim().isEmpty()) {
            html.append("                                <div class=\"content-section\">\n");
            html.append("                                    <strong>Headers:</strong>\n");
            html.append("                                    <pre class=\"headers-content\">").append(formatHeaders(result.getStep().getHeaders())).append("</pre>\n");
            html.append("                                </div>\n");
        }
        if (result.getRequest() != null && !result.getRequest().trim().isEmpty()) {
            String prettyRequest = formatJson(result.getRequest());
            html.append("                                <div class=\"content-section\">\n");
            html.append("                                    <strong>Body:</strong>\n");
            html.append("                                    <pre class=\"json-content\">").append(escapeHtml(prettyRequest)).append("</pre>\n");
            html.append("                                </div>\n");
        }
        html.append("                            </div>\n");
        html.append("                        </details>\n");
        html.append("                    </div>\n");
        
        // Response Column (Collapsed)
        html.append("                    <div class=\"table-cell response-cell\">\n");
        html.append("                        <details>\n");
        html.append("                            <summary class=\"toggle-summary\">Response Details</summary>\n");
        html.append("                            <div class=\"response-content\">\n");
        html.append("                                <div class=\"content-section\">\n");
        html.append("                                    <strong>Status Code:</strong> <span class=\"status-code ").append(getStatusCodeClass(result.getStatusCode())).append("\">").append(result.getStatusCode()).append("</span>\n");
        html.append("                                </div>\n");
        if (result.getResponseHeaders() != null && !result.getResponseHeaders().trim().isEmpty()) {
            html.append("                                <div class=\"content-section\">\n");
            html.append("                                    <strong>Headers:</strong>\n");
            html.append("                                    <pre class=\"headers-content\">").append(escapeHtml(result.getResponseHeaders())).append("</pre>\n");
            html.append("                                </div>\n");
        }
        if (result.getResponse() != null && !result.getResponse().trim().isEmpty()) {
            String prettyResponse = formatJson(result.getResponse());
            html.append("                                <div class=\"content-section\">\n");
            html.append("                                    <strong>Body:</strong>\n");
            html.append("                                    <pre class=\"json-content\">").append(escapeHtml(prettyResponse)).append("</pre>\n");
            html.append("                                </div>\n");
        }
        html.append("                            </div>\n");
        html.append("                        </details>\n");
        html.append("                    </div>\n");
        
        // Status Column
        html.append("                    <div class=\"table-cell status-cell\">\n");
        html.append("                        <div class=\"status-badge ").append(result.getStatusClass()).append("\">").append(result.isSuccess() ? "PASS" : "FAIL").append("</div>\n");
        html.append("                        <div class=\"status-details\">\n");
        html.append("                            <div>Code: ").append(result.getStatusCode()).append("</div>\n");
        html.append("                            <div>Time: ").append(result.getExecutionTime()).append("ms</div>\n");
        html.append("                        </div>\n");
        html.append("                    </div>\n");
        
        html.append("                </div>\n");
        
        return html.toString();
    }
    
    private static String formatJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return "";
        }
        try {
            Object jsonObject = objectMapper.readValue(json, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject);
        } catch (Exception e) {
            return json; // Return original if parsing fails
        }
    }
    
    private static String getStatusCodeClass(int statusCode) {
        if (statusCode >= 200 && statusCode < 300) {
            return "success";
        } else if (statusCode >= 400 && statusCode < 500) {
            return "client-error";
        } else if (statusCode >= 500) {
            return "server-error";
        } else {
            return "unknown";
        }
    }
    
    private static String getReportStyles() {
        return "body {\n" +
                "    font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;\n" +
                "    margin: 0;\n" +
                "    padding: 0;\n" +
                "    background-color: #f5f5f5;\n" +
                "    color: #333;\n" +
                "}\n" +
                "\n" +
                ".container {\n" +
                "    max-width: 1200px;\n" +
                "    margin: 0 auto;\n" +
                "    padding: 20px;\n" +
                "}\n" +
                "\n" +
                "header {\n" +
                "    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
                "    color: white;\n" +
                "    padding: 30px;\n" +
                "    border-radius: 10px;\n" +
                "    margin-bottom: 30px;\n" +
                "    box-shadow: 0 4px 6px rgba(0,0,0,0.1);\n" +
                "}\n" +
                "\n" +
                "header h1 {\n" +
                "    margin: 0 0 20px 0;\n" +
                "    font-size: 2.5em;\n" +
                "    text-align: center;\n" +
                "}\n" +
                "\n" +
                ".summary {\n" +
                "    display: flex;\n" +
                "    justify-content: space-around;\n" +
                "    flex-wrap: wrap;\n" +
                "    gap: 20px;\n" +
                "}\n" +
                "\n" +
                ".summary-item {\n" +
                "    text-align: center;\n" +
                "}\n" +
                "\n" +
                ".summary-item .label {\n" +
                "    display: block;\n" +
                "    font-size: 0.9em;\n" +
                "    opacity: 0.9;\n" +
                "    margin-bottom: 5px;\n" +
                "}\n" +
                "\n" +
                ".summary-item .value {\n" +
                "    display: block;\n" +
                "    font-size: 1.5em;\n" +
                "    font-weight: bold;\n" +
                "}\n" +
                "\n" +
                ".controls {\n" +
                "    margin-bottom: 20px;\n" +
                "    text-align: center;\n" +
                "}\n" +
                "\n" +
                ".controls button {\n" +
                "    background: #007bff;\n" +
                "    color: white;\n" +
                "    border: none;\n" +
                "    padding: 10px 20px;\n" +
                "    margin: 0 5px;\n" +
                "    border-radius: 5px;\n" +
                "    cursor: pointer;\n" +
                "    font-size: 14px;\n" +
                "    transition: background-color 0.3s;\n" +
                "}\n" +
                "\n" +
                ".controls button:hover {\n" +
                "    background: #0056b3;\n" +
                "}\n" +
                "\n" +
                ".step {\n" +
                "    background: white;\n" +
                "    border-radius: 10px;\n" +
                "    margin-bottom: 20px;\n" +
                "    box-shadow: 0 2px 4px rgba(0,0,0,0.1);\n" +
                "    overflow: hidden;\n" +
                "    transition: transform 0.2s;\n" +
                "}\n" +
                "\n" +
                ".step:hover {\n" +
                "    transform: translateY(-2px);\n" +
                "    box-shadow: 0 4px 8px rgba(0,0,0,0.15);\n" +
                "}\n" +
                "\n" +
                ".table-header {\n" +
                "    display: grid;\n" +
                "    grid-template-columns: 60px 1fr 1fr 1fr 100px;\n" +
                "    background: #495057;\n" +
                "    color: white;\n" +
                "    font-weight: bold;\n" +
                "    padding: 15px;\n" +
                "    gap: 15px;\n" +
                "}\n" +
                "\n" +
                ".header-cell {\n" +
                "    padding: 10px;\n" +
                "    text-align: center;\n" +
                "    border-right: 1px solid #6c757d;\n" +
                "}\n" +
                "\n" +
                ".header-cell:last-child {\n" +
                "    border-right: none;\n" +
                "}\n" +
                "\n" +
                ".table-row {\n" +
                "    display: grid;\n" +
                "    grid-template-columns: 60px 1fr 1fr 1fr 100px;\n" +
                "    border-bottom: 1px solid #e9ecef;\n" +
                "    min-height: 200px;\n" +
                "    gap: 15px;\n" +
                "    transition: background-color 0.2s;\n" +
                "}\n" +
                "\n" +
                ".table-row:hover {\n" +
                "    background-color: #f8f9fa;\n" +
                "}\n" +
                "\n" +
                ".table-row.success {\n" +
                "    border-left: 5px solid #28a745;\n" +
                "    background: linear-gradient(90deg, rgba(40,167,69,0.05) 0%, transparent 100%);\n" +
                "}\n" +
                "\n" +
                ".table-row.fail {\n" +
                "    border-left: 5px solid #dc3545;\n" +
                "    background: linear-gradient(90deg, rgba(220,53,69,0.05) 0%, transparent 100%);\n" +
                "}\n" +
                "\n" +
                ".table-cell {\n" +
                "    padding: 15px;\n" +
                "    border-right: 1px solid #e9ecef;\n" +
                "    overflow: hidden;\n" +
                "}\n" +
                "\n" +
                ".table-cell:last-child {\n" +
                "    border-right: none;\n" +
                "}\n" +
                "\n" +
                ".sno-cell {\n" +
                "    display: flex;\n" +
                "    align-items: center;\n" +
                "    justify-content: center;\n" +
                "    font-weight: bold;\n" +
                "    font-size: 1.1em;\n" +
                "}\n" +
                "\n" +
                ".sno {\n" +
                "    background: #6c757d;\n" +
                "    color: white;\n" +
                "    width: 30px;\n" +
                "    height: 30px;\n" +
                "    border-radius: 50%;\n" +
                "    display: flex;\n" +
                "    align-items: center;\n" +
                "    justify-content: center;\n" +
                "    font-size: 0.9em;\n" +
                "}\n" +
                "\n" +
                ".status-cell {\n" +
                "    display: flex;\n" +
                "    flex-direction: column;\n" +
                "    align-items: center;\n" +
                "    justify-content: center;\n" +
                "    gap: 10px;\n" +
                "}\n" +
                "\n" +
                ".status-indicator {\n" +
                "    width: 16px;\n" +
                "    height: 16px;\n" +
                "    border-radius: 50%;\n" +
                "    flex-shrink: 0;\n" +
                "}\n" +
                "\n" +
                ".status-indicator.success {\n" +
                "    background-color: #28a745;\n" +
                "    box-shadow: 0 0 10px rgba(40,167,69,0.4);\n" +
                "}\n" +
                "\n" +
                ".status-indicator.fail {\n" +
                "    background-color: #dc3545;\n" +
                "    box-shadow: 0 0 10px rgba(220,53,69,0.4);\n" +
                "}\n" +
                "\n" +
                ".status-text {\n" +
                "    font-weight: bold;\n" +
                "    font-size: 1.1em;\n" +
                "    padding: 4px 8px;\n" +
                "    border-radius: 4px;\n" +
                "}\n" +
                "\n" +
                ".status-text.success {\n" +
                "    background-color: #d4edda;\n" +
                "    color: #155724;\n" +
                "}\n" +
                "\n" +
                ".status-text.fail {\n" +
                "    background-color: #f8d7da;\n" +
                "    color: #721c24;\n" +
                "}\n" +
                "\n" +
                ".status-details {\n" +
                "    font-size: 0.8em;\n" +
                "    color: #6c757d;\n" +
                "    text-align: center;\n" +
                "}\n" +
                "\n" +
                ".step {\n" +
                "    background: white;\n" +
                "    border-radius: 10px;\n" +
                "    margin-bottom: 20px;\n" +
                "    box-shadow: 0 2px 4px rgba(0,0,0,0.1);\n" +
                "    overflow: hidden;\n" +
                "    transition: transform 0.2s;\n" +
                "}\n" +
                "\n" +
                ".step:hover {\n" +
                "    transform: translateY(-2px);\n" +
                "    box-shadow: 0 4px 8px rgba(0,0,0,0.15);\n" +
                "}\n" +
                "\n" +
                ".step-header {\n" +
                "    padding: 20px;\n" +
                "    display: flex;\n" +
                "    justify-content: space-between;\n" +
                "    align-items: center;\n" +
                "    border-left: 5px solid #ddd;\n" +
                "}\n" +
                "\n" +
                ".step-header.success {\n" +
                "    border-left-color: #28a745;\n" +
                "    background: linear-gradient(90deg, rgba(40,167,69,0.1) 0%, transparent 100%);\n" +
                "}\n" +
                "\n" +
                ".step-header.fail {\n" +
                "    border-left-color: #dc3545;\n" +
                "    background: linear-gradient(90deg, rgba(220,53,69,0.1) 0%, transparent 100%);\n" +
                "}\n" +
                "\n" +
                ".step-info {\n" +
                "    display: flex;\n" +
                "    align-items: center;\n" +
                "    gap: 15px;\n" +
                "}\n" +
                "\n" +
                ".step-number {\n" +
                "    background: #6c757d;\n" +
                "    color: white;\n" +
                "    padding: 5px 10px;\n" +
                "    border-radius: 15px;\n" +
                "    font-size: 0.9em;\n" +
                "    font-weight: bold;\n" +
                "}\n" +
                "\n" +
                ".step-name {\n" +
                "    font-weight: bold;\n" +
                "    font-size: 1.1em;\n" +
                "}\n" +
                "\n" +
                ".step-method {\n" +
                "    background: #17a2b8;\n" +
                "    color: white;\n" +
                "    padding: 3px 8px;\n" +
                "    border-radius: 3px;\n" +
                "    font-size: 0.8em;\n" +
                "    font-weight: bold;\n" +
                "}\n" +
                "\n" +
                ".step-status {\n" +
                "    display: flex;\n" +
                "    align-items: center;\n" +
                "    gap: 15px;\n" +
                "    font-size: 0.9em;\n" +
                "}\n" +
                "\n" +
                ".status-code {\n" +
                "    padding: 3px 8px;\n" +
                "    border-radius: 3px;\n" +
                "    font-weight: bold;\n" +
                "}\n" +
                "\n" +
                ".execution-time {\n" +
                "    color: #6c757d;\n" +
                "}\n" +
                "\n" +
                ".timestamp {\n" +
                "    color: #6c757d;\n" +
                "    font-size: 0.8em;\n" +
                "}\n" +
                "\n" +
                ".error-message {\n" +
                "    background: #f8d7da;\n" +
                "    color: #721c24;\n" +
                "    padding: 15px;\n" +
                "    border-left: 4px solid #dc3545;\n" +
                "    margin: 0 20px 10px 20px;\n" +
                "    border-radius: 0 5px 5px 0;\n" +
                "}\n" +
                "\n" +
                ".step-details {\n" +
                "    padding: 0 20px 20px 20px;\n" +
                "}\n" +
                "\n" +
                "details {\n" +
                "    margin-bottom: 15px;\n" +
                "    border: 1px solid #e9ecef;\n" +
                "    border-radius: 5px;\n" +
                "    overflow: hidden;\n" +
                "}\n" +
                "\n" +
                "summary {\n" +
                "    background: #f8f9fa;\n" +
                "    padding: 15px;\n" +
                "    cursor: pointer;\n" +
                "    font-weight: bold;\n" +
                "    border-bottom: 1px solid #e9ecef;\n" +
                "    transition: background-color 0.2s;\n" +
                "}\n" +
                "\n" +
                "summary:hover {\n" +
                "    background: #e9ecef;\n" +
                "}\n" +
                "\n" +
                ".detail-content {\n" +
                "    padding: 15px;\n" +
                "}\n" +
                "\n" +
                ".detail-row {\n" +
                "    margin-bottom: 15px;\n" +
                "}\n" +
                "\n" +
                ".detail-row:last-child {\n" +
                "    margin-bottom: 0;\n" +
                "}\n" +
                "\n" +
                ".detail-row strong {\n" +
                "    display: block;\n" +
                "    margin-bottom: 5px;\n" +
                "    color: #495057;\n" +
                "}\n" +
                "\n" +
                "pre {\n" +
                "    background: #f8f9fa;\n" +
                "    border: 1px solid #e9ecef;\n" +
                "@media (max-width: 768px) {\n" +
                "    .container {\n" +
                "        padding: 10px;\n" +
                "    }\n" +
                "    \n" +
                "    .step-header {\n" +
                "        flex-direction: column;\n" +
                "        align-items: flex-start;\n" +
                "        gap: 10px;\n" +
                "    }\n" +
                "    \n" +
                "    .step-info {\n" +
                "        flex-wrap: wrap;\n" +
                "    }\n" +
                "    \n" +
                "    .step-status {\n" +
                "        flex-wrap: wrap;\n" +
                "        gap: 10px;\n" +
                "    }\n" +
                "    \n" +
                "    .summary {\n" +
                "        flex-direction: column;\n" +
                "        gap: 10px;\n" +
                "    }\n" +
                "}\n";
    }
    
    private static String getReportScript() {
        return "function toggleAll() {\n" +
                "    const details = document.querySelectorAll('details');\n" +
                "    const allOpen = Array.from(details).every(detail => detail.open);\n" +
                "    \n" +
                "    details.forEach(detail => {\n" +
                "        detail.open = !allOpen;\n" +
                "    });\n" +
                "}\n" +
                "\n" +
                "function showOnlyFailed() {\n" +
                "    const steps = document.querySelectorAll('.step');\n" +
                "    steps.forEach(step => {\n" +
                "        if (step.dataset.status === 'fail') {\n" +
                "            step.classList.remove('hidden');\n" +
                "        } else {\n" +
                "            step.classList.add('hidden');\n" +
                "        }\n" +
                "    });\n" +
                "}\n" +
                "\n" +
                "function showAll() {\n" +
                "    const steps = document.querySelectorAll('.step');\n" +
                "    steps.forEach(step => {\n" +
                "        step.classList.remove('hidden');\n" +
                "    });\n" +
                "}\n" +
                "\n" +
                "// Auto-expand failed steps\n" +
                "document.addEventListener('DOMContentLoaded', function() {\n" +
                "    const failedSteps = document.querySelectorAll('.step[data-status=\"fail\"] details');\n" +
                "    failedSteps.forEach(detail => {\n" +
                "        detail.open = true;\n" +
                "    });\n" +
                "});\n";
    }
    
    private static long countPassed(List<StepResult> results) {
        return results.stream().filter(StepResult::isSuccess).count();
    }
    
    private static long countFailed(List<StepResult> results) {
        return results.stream().filter(r -> !r.isSuccess()).count();
    }
    
    private static String formatHeaders(String headers) {
        if (headers == null || headers.trim().isEmpty()) {
            return "";
        }
        
        StringBuilder formatted = new StringBuilder();
        String[] headerPairs = headers.split(";");
        for (String pair : headerPairs) {
            pair = pair.trim();
            if (pair.contains(":")) {
                String[] parts = pair.split(":", 2);
                formatted.append(parts[0].trim()).append(": ").append(parts[1].trim()).append("\n");
            }
        }
        return formatted.toString();
    }
    
    private static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
}
