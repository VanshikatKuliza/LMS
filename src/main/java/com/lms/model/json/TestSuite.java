package com.lms.model.json;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * JSON model class for test suite containing multiple test cases
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestSuite {
    @JsonProperty("testSuite")
    private String testSuiteName;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("tests")
    private List<TestCase> tests;
    
    // Default constructor for Jackson
    public TestSuite() {}
    
    public String getTestSuiteName() {
        return testSuiteName;
    }
    
    public void setTestSuiteName(String testSuiteName) {
        this.testSuiteName = testSuiteName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public List<TestCase> getTests() {
        return tests;
    }
    
    public void setTests(List<TestCase> tests) {
        this.tests = tests;
    }
}
