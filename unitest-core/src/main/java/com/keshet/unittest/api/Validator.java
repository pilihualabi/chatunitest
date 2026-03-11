package com.keshet.unittest.api;

import org.junit.platform.launcher.listeners.TestExecutionSummary;
import com.keshet.unittest.dto.PromptInfo;

import java.nio.file.Path;

public interface Validator {

    boolean syntacticValidate(String code);
    boolean semanticValidate(String code, String className, Path outputPath, PromptInfo promptInfo);
    boolean runtimeValidate(String fullTestName);
    public boolean compile(String className, Path outputPath, PromptInfo promptInfo);
    public TestExecutionSummary execute(String fullTestName);
}
