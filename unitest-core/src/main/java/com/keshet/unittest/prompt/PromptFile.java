package com.keshet.unittest.prompt;

import static com.keshet.unittest.parser.ProjectParser.config;

public enum PromptFile {
    // 定义枚举常量及其对应的模板文件名
    chatunitest_init("PROMPT_TEMPLATE_INIT", "PROMPT_TEMPLATE_INIT_SYSTEM"),
    chatunitest_repair("PROMPT_TEMPLATE_REPAIR", "PROMPT_TEMPLATE_INIT_SYSTEM"),
    testpilot_init("PROMPT_TEMPLATE_TESTPILOT_INIT", "PROMPT_TEMPLATE_INIT_SYSTEM"),
    testpilot_repair("PROMPT_TEMPLATE_REPAIR", "PROMPT_TEMPLATE_INIT_SYSTEM");
    // 成员变量
    private final String generate;
    private final String generateSystem;
    // 构造函数
    PromptFile(String generate, String generateSystem) {
        this.generate = generate;
        this.generateSystem = generateSystem;
    }

    public String getGenerate() {
        return config.getProperties().getProperty(this.generate);
    }

    public String getGenerateSystem() {
        return config.getProperties().getProperty(this.generateSystem);
    }
}
