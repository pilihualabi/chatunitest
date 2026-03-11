package com.keshet.unittest.pipeline.step;

import com.keshet.unittest.api.PreProcess;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.api.impl.PreProcessorImpl;
import com.keshet.unittest.parser.ProjectParser;

/**
 * 准备阶段，负责解析项目结构和代码，为后续的测试生成做好准备
 */
public  class Preparation {
    private final Config config;

    public Preparation(Config config) {
        this.config = config;
    }

    public void execute() {
        PreProcessorImpl preProcessorImpl = new PreProcessorImpl(new ProjectParser(config), config.getProject(), config.getParseOutput(), config.getLogger());
        process(preProcessorImpl);
    }

    public void process(PreProcess preProcessor) {
        preProcessor.process();
    }
}
