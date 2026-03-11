
package com.keshet.unittest.pipeline;

import com.keshet.unittest.config.Config;
import com.keshet.unittest.api.impl.PromptConstructorImpl;
import com.keshet.unittest.pipeline.strategy.TestPilotStrategy;
import com.keshet.unittest.pipeline.step.*;
import com.keshet.unittest.dto.ClassInfo;
import com.keshet.unittest.dto.MethodInfo;

/**
 * PipelineImpl 是 Pipeline 接口的一个具体实现类，负责定义整个测试生成和修复的流程。
 * 包含准备阶段、生成测试、验证测试和修复测试等步骤的具体实现
 * 通过工厂方法 createPhase，根据配置选择不同的测试生成和修复策略，从而实现不同的测试生成和修复流程
 */
public class PipelineImpl implements Pipeline {
    public enum PhaseType {
        TESTPILOT
    }

    protected final Config config;

    public PipelineImpl(Config config) {
        this.config = config;
    }

    public void prepare() {
        createPreparation().execute();
    }

    public PromptConstructorImpl generatePrompt(ClassInfo classInfo, MethodInfo methodInfo, int num) {
        return createPromptGeneration(classInfo, methodInfo).execute(num);
    }

    public void generateTest(PromptConstructorImpl pc) {
        createTestGeneration().execute(pc);
    }

    public boolean validateTest(PromptConstructorImpl pc) {

        return createValidation().execute(pc);
    }

    public void repairTest(PromptConstructorImpl pc) {
        createRepairTask().execute(pc);
    }
    // Factory methods to create task instances
    protected Preparation createPreparation() {
        return new Preparation(config);
    }

    protected PromptGeneration createPromptGeneration(ClassInfo classInfo, MethodInfo methodInfo) {
        return new PromptGeneration(config, classInfo, methodInfo);
    }

    protected TestGeneration createTestGeneration() {
        return new TestGeneration(config);
    }

    protected Validation createValidation() {
        return new Validation(config);
    }

    protected Repair createRepairTask() {
        return new Repair(config);
    }


    // Factory method to select the appropriate Phase subclass based on config
    public static PipelineImpl createPhase(Config config) {
        // Example logic to select Phase subclass based on config properties
        String phaseTypeString = config.getPhaseType();

        try {
            PhaseType phaseType = PhaseType.valueOf(phaseTypeString); // todo 这里似乎如果没有找到枚举对象会直接崩溃
            switch (phaseType) {
                case TESTPILOT:
                    return new TestPilotStrategy(config);
                default:
                    return new PipelineImpl(config); // Default or fallback Phase
            }
        }catch (IllegalArgumentException e) {
            return new PipelineImpl(config); // Default or fallback Phase
        }

    }
}