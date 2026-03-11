package com.keshet.unittest.api.impl;

import com.keshet.unittest.api.Runner;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.dto.MethodInfo;
import com.keshet.unittest.runner.ClassRunner;
import com.keshet.unittest.runner.MethodRunner;
import java.io.IOException;

/**
 * 实现了Runner接口，负责运行测试类和测试方法
 */
public class RunnerImpl implements Runner {
    Config config;

    public RunnerImpl(Config config) {
        this.config = config;
    }

    public void runClass(String fullClassName) {
        try {
            new ClassRunner(config, fullClassName).start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void runMethod(String fullClassName, MethodInfo methodInfo) {
        try {
            selectRunner(config.getPhaseType(), fullClassName, methodInfo);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void selectRunner(String phaseType, String fullClassName, MethodInfo methodInfo) throws IOException {
        // Map templateName to a specific PromptFile enum constant
        switch (phaseType) {
            default:
                new MethodRunner(config, fullClassName, methodInfo).start();
                break;
        }
    }
}
