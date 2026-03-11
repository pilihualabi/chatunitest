package com.keshet.unittest.pipeline.step;

import com.keshet.unittest.config.Config;
import com.keshet.unittest.api.impl.PromptConstructorImpl;

/**
 * 修复阶段，负责根据测试生成的结果进行代码修复
 */
public class Repair {
    private final Config config;

    public Repair(Config config) {
        this.config = config;
    }

    public void execute(PromptConstructorImpl pc) {
        new TestGeneration(config).execute(pc);
    }
}
