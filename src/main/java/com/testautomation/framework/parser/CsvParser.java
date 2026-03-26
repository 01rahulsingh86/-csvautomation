package com.testautomation.framework.parser;

import com.testautomation.framework.model.TestStep;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {
    
    public static List<TestStep> parseCsv(String filePath) throws IOException {
        List<TestStep> steps = new ArrayList<>();
        
        try (Reader reader = new FileReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader("step", "api_name", "method", "url", "headers", "body_file", 
                              "overrides", "extract", "assertions", "depends_on", "retry", "condition")
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .build())) {
            
            for (CSVRecord record : csvParser) {
                TestStep step = new TestStep();
                
                step.setStep(parseInt(record.get("step")));
                step.setApiName(record.get("api_name"));
                step.setMethod(record.get("method"));
                step.setUrl(record.get("url"));
                step.setHeaders(record.get("headers"));
                step.setBodyFile(record.get("body_file"));
                step.setOverrides(record.get("overrides"));
                step.setExtract(record.get("extract"));
                step.setAssertions(record.get("assertions"));
                step.setDependsOn(record.get("depends_on"));
                step.setRetryCount(parseInt(record.get("retry")));
                step.setCondition(record.get("condition"));
                
                steps.add(step);
            }
        }
        
        return steps;
    }
    
    private static int parseInt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
