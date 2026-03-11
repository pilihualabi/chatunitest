package com.keshet.unittest.pipeline.step;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.output.Response;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.api.impl.ChatGenerator;
import com.keshet.unittest.api.impl.PromptConstructorImpl;
import com.keshet.unittest.api.impl.RepairerImpl;
import com.keshet.unittest.api.impl.obfuscator.Obfuscator;
import com.keshet.unittest.dto.MethodInfo;
import com.keshet.unittest.dto.PromptInfo;
import com.keshet.unittest.dto.RoundRecord;
import com.keshet.unittest.dto.TestSkeleton;
import com.keshet.unittest.prompt.PromptGenerator;
import com.keshet.unittest.runner.MethodRunner;
import com.keshet.unittest.util.code.CodeExtractor;
import dev.langchain4j.data.message.ChatMessage;

import java.util.List;

/**
 * 测试生成阶段
 */
public class TestGeneration {
    protected final Config config;
    protected PromptGenerator promptGenerator;
    protected MethodInfo methodInfo;

    public TestGeneration(Config config) {
        this.config = config;
    }

    public void setUp(PromptInfo promptInfo) {
        this.promptGenerator = new PromptGenerator(config);
        this.methodInfo = promptInfo.getMethodInfo();
    }

    public void execute(PromptConstructorImpl pc) {

        PromptInfo promptInfo = pc.getPromptInfo();
        if (promptGenerator == null) {
            setUp(promptInfo);
        }

        assert (promptInfo.getRound() != null);

        int rounds = promptInfo.getRound();
        promptInfo.addRecord(new RoundRecord(rounds));
        RoundRecord record = promptInfo.getRecords().get(rounds);
        record.setAttempt(promptInfo.getTestNum());

        if (rounds == 0) {
            config.getLogger().info("Generating test for method < " + methodInfo.methodName + " > round " + rounds + " ...");
        } else {
            config.getLogger().info("Fixing test for method < " + methodInfo.methodName + " > round " + rounds + " ...");
        }

        List<ChatMessage> prompt;
        String code;
        if (config.isEnableObfuscate()) {
            Obfuscator obfuscator = new Obfuscator(config);
            PromptInfo obfuscatedPromptInfo = new PromptInfo(promptInfo);
            obfuscator.obfuscatePromptInfo(obfuscatedPromptInfo);
            prompt = promptGenerator.generateMessages(obfuscatedPromptInfo,config.getPhaseType());
            code = generateTest(prompt, record);
            if (!record.isHasCode()) {
                promptInfo.setUnitTest("");
                return;
            }
            code = obfuscator.deobfuscateJava(code);
        } else {
            prompt = promptGenerator.generateMessages(promptInfo,config.getPhaseType());
            code = generateTest(prompt, record);
            if (!record.isHasCode()) {
                promptInfo.setUnitTest("");
                return;
            }
        }
        RepairerImpl repair = new RepairerImpl(config, pc);
        if (CodeExtractor.isTestMethod(code)) {
            TestSkeleton skeleton = new TestSkeleton(promptInfo); // test skeleton to wrap a test method
            code = skeleton.build(code);
        } else {
            code = repair.ruleBasedRepair(code);
        }
        promptInfo.setUnitTest(code);
        record.setCode(code);
    }

    public String generateTest(List<ChatMessage> prompt, RoundRecord record) {
        if (MethodRunner.isExceedMaxTokens(config.getMaxPromptTokens(), prompt)) {
            config.getLogger().error("Exceed max prompt tokens: " + methodInfo.methodName + " Skipped.");
            record.setPromptToken(-1);
            record.setHasCode(false);
            return "";
        }
        config.getLogger().debug("[Prompt]:\n" + prompt);

        Response<AiMessage> response = ChatGenerator.chat(config, prompt);
        String content = response.content().text();
        config.getLogger().debug("[Response]:\n" + content);
        String code = ChatGenerator.extractCode(content);

        record.setPrompt(prompt);
        record.setResponse(content);
        if (response.tokenUsage() != null) {
            record.setPromptToken(response.tokenUsage().inputTokenCount());
            record.setResponseToken(response.tokenUsage().outputTokenCount());
        }
        if (code.isEmpty()) {
            config.getLogger().info("Test for method < " + methodInfo.methodName + " > extract code failed");
            record.setHasCode(false);
            return "";
        }
        record.setHasCode(true);
        return code;
    }

}
