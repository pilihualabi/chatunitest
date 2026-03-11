package com.keshet.unittest.prompt;

import com.keshet.unittest.dto.PromptInfo;
import com.keshet.unittest.dto.TestMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.prompt.template.PromptTemplate;
import com.keshet.unittest.llm.TokenCounter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PromptGenerator 负责根据 PromptInfo 和配置生成适合 LLM 输入的消息列表
 * 它使用 PromptTemplate 来渲染系统提示和用户提示，并且在修复阶段会处理错误信息以适应模型的输入限制
 */
public class PromptGenerator {
    public Config config;
    public PromptTemplate promptTemplate;

    public PromptGenerator(Config config) {
        this.config = config;
        this.promptTemplate = new PromptTemplate(config, config.properties, config.getPromptPath(), config.getMaxPromptTokens());
    }

    public void setConfig(Config config) {
        this.config = config;
        this.promptTemplate = new PromptTemplate(config, config.properties, config.getPromptPath(), config.getMaxPromptTokens());
    }

    public List<ChatMessage> generateMessages(PromptInfo promptInfo) {
        List<ChatMessage> chatMessages = new ArrayList<>();
        if (promptInfo.errorMsg == null) {
            chatMessages.add(SystemMessage.from(createSystemPrompt(promptInfo, promptTemplate.TEMPLATE_INIT_SYSTEM)));
            chatMessages.add(UserMessage.from(createUserPrompt(promptInfo, promptTemplate.TEMPLATE_INIT)));
        } else {
            chatMessages.add(UserMessage.from(createUserPrompt(promptInfo, promptTemplate.TEMPLATE_REPAIR)));
        }
        return chatMessages;
    }

    public List<ChatMessage> generateMessages(PromptInfo promptInfo, String templateName) {
        List<ChatMessage> chatMessages = new ArrayList<>();
        if (promptInfo.errorMsg == null) {
            chatMessages.add(SystemMessage.from(createSystemPrompt(promptInfo, selectPromptFile(templateName, false).getGenerateSystem())));
            chatMessages.add(UserMessage.from(createUserPrompt(promptInfo, selectPromptFile(templateName, false).getGenerate())));
        } else {
            processRepair(promptInfo);
            chatMessages.add(SystemMessage.from(createSystemPrompt(promptInfo, selectPromptFile(templateName, true).getGenerateSystem())));
            chatMessages.add(UserMessage.from(createUserPrompt(promptInfo, selectPromptFile(templateName, true).getGenerate())));
        }
        return chatMessages;
    }

    public PromptFile selectPromptFile(String templateName, boolean ifRepair) {
        if (ifRepair) {
            return getRepairPromptFile(templateName);
        }
        return getInitPromptFile(templateName);
    }

    private PromptFile getRepairPromptFile(String templateName) {
        switch (templateName) {
            case "TESTPILOT":
                return PromptFile.testpilot_repair;
            case "SYMPROMPT":
                return PromptFile.chatunitest_repair;
            default:
                return PromptFile.chatunitest_repair;
        }
    }

    private PromptFile getInitPromptFile(String templateName) {
        switch (templateName) {
            case "TESTPILOT":
                return PromptFile.testpilot_init;
            default:
                return PromptFile.chatunitest_init;
        }
    }

    public String createUserPrompt(PromptInfo promptInfo, String templateName) {
        try {
            this.promptTemplate.buildDataModel(config, promptInfo);
            if (templateName.equals(promptTemplate.TEMPLATE_REPAIR)) {
                return promptTemplate.renderTemplate(promptTemplate.TEMPLATE_REPAIR);
            } else {
                return promptTemplate.renderTemplate(templateName);
            }
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while generating the user prompt: " + e);
        }
    }

    public String createSystemPrompt(PromptInfo promptInfo, String templateName) {
        try {
            this.promptTemplate.buildDataModel(config, promptInfo);
            return promptTemplate.renderTemplate(templateName);
        } catch (Exception e) {
            if (e instanceof IOException) {
                return "";
            }
            throw new RuntimeException("An error occurred while generating the system prompt: " + e);
        }
    }

    public String buildCOT(COT<?> cot) {
        return "";
    }

    public String buildTOT(TOT<?> tot) {
        return "";
    }

    public void processRepair(PromptInfo promptInfo){
        int promptTokens = TokenCounter.countToken(promptInfo.getUnitTest())
                + TokenCounter.countToken(promptInfo.getMethodSignature())
                + TokenCounter.countToken(promptInfo.getClassName())
                + TokenCounter.countToken(promptInfo.getContext())
                + TokenCounter.countToken(promptInfo.getOtherMethodBrief());
        int allowedTokens = Math.max(config.getMaxPromptTokens() - promptTokens, config.getMinErrorTokens());
        TestMessage errorMsg = promptInfo.getErrorMsg();
        String processedErrorMsg = "";
        for (String error : errorMsg.getErrorMessage()) {
            if (TokenCounter.countToken(processedErrorMsg + error + "\n") <= allowedTokens) {
                processedErrorMsg += error + "\n";
            }
        }
        config.getLogger().debug("Allowed tokens: " + allowedTokens);
        config.getLogger().debug("Processed error message: \n" + processedErrorMsg);

        promptTemplate.dataModel.put("unit_test", promptInfo.getUnitTest());
        promptTemplate.dataModel.put("error_message", processedErrorMsg);
    }
 }
