package com.keshet.unittest.pipeline;

import com.keshet.unittest.api.impl.PromptConstructorImpl;
import com.keshet.unittest.dto.ClassInfo;
import com.keshet.unittest.dto.MethodInfo;

import java.io.IOException;

/**
 * Pipeline 接口定义了整个测试生成和修复的流程，包括准备阶段、生成测试、验证测试和修复测试等步骤
 * 不同的实现类可以根据具体的需求来实现这些步骤，从而形成不同的测试生成和修复策略。
 */
public interface Pipeline {
    void prepare();
    PromptConstructorImpl generatePrompt(ClassInfo classInfo, MethodInfo methodInfo, int num) throws IOException;
    void generateTest(PromptConstructorImpl pc);
    boolean validateTest(PromptConstructorImpl pc);
    void repairTest(PromptConstructorImpl pc);
}
