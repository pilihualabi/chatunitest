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

    // private void setSymPromptInitData() {
    //     promptTemplate.dataModel.put("minPaths", SYMPROMPT.convertedPaths);
    // }

    // private void setTelpaInitData() {
    //     promptTemplate.dataModel.put("forward_analysis", TELPA.forwardAnalysis);
    //     promptTemplate.dataModel.put("backward_analysis", TELPA.backwardAnalysis);
    //     promptTemplate.dataModel.put("counter_examples", TELPA.counterExampleCode);
    // }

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
//}

// package zju.cst.aces.prompt;

// import zju.cst.aces.api.config.Config;
// import zju.cst.aces.dto.*;
// import zju.cst.aces.prompt.template.PromptTemplate;
// import zju.cst.aces.util.TokenCounter;

// import java.io.IOException;
// import java.util.*;
// import java.util.stream.Collectors;

// import dev.langchain4j.data.message.ChatMessage;
// import dev.langchain4j.data.message.SystemMessage;
// import dev.langchain4j.data.message.UserMessage;

// public class PromptGenerator {
//     public Config config;
//     public PromptTemplate promptTemplate;

//     public PromptGenerator(Config config) {
//         this.config = config;
//         this.promptTemplate = new PromptTemplate(config, config.properties, config.getPromptPath(), config.getMaxPromptTokens());
//     }

//     public void setConfig(Config config) {
//         this.config = config;
//         this.promptTemplate = new PromptTemplate(config, config.properties, config.getPromptPath(), config.getMaxPromptTokens());
//     }

// //    /**
// //     * Generate messages for hits
// //     * @param promptInfo
// //     * @return
// //     */
// //    public List<ChatMessage> generateTestForHITS(PromptInfo promptInfo) {
// //        List<ChatMessage> chatMessages = new ArrayList<>();
// //        if (promptInfo.errorMsg == null) { // round 0
// //            chatMessages.add(ChatMessage.ofSystem(createSystemPrompt(promptInfo, promptTemplate.TEMPLATE_SYS_GEN)));
// //            chatMessages.add(ChatMessage.of(createUserPrompt(promptInfo, promptTemplate.TEMPLATE_GEN_CODE)));
// //        } else {
// //            chatMessages.add(ChatMessage.ofSystem(createSystemPrompt(promptInfo, promptTemplate.TEMPLATE_HITS_SYS_REPAIR)));
// //            chatMessages.add(ChatMessage.of(createUserPrompt(promptInfo, promptTemplate.TEMPLATE_HITS_REPAIR)));
// //        }
// //        return chatMessages;
// //    }
// //
// //    /**
// //     * Generate slices for hits
// //     * @param promptInfo
// //     * @return
// //     */
// //    public List<ChatMessage> generateSliceForHITS(PromptInfo promptInfo) {
// //        List<ChatMessage> chatMessages = new ArrayList<>();
// //        chatMessages.add(ChatMessage.ofSystem(createSystemPrompt(promptInfo, promptTemplate.TEMPLATE_SYS_GEN))); //todo 为空
// //        chatMessages.add(ChatMessage.of(createUserPrompt(promptInfo, promptTemplate.TEMPLATE_GEN_SLICE)));
// //        return chatMessages;
// //    }

//     /**
//      * Generate messages by promptInfo with no errors (generation - round 0) or errors (repair - round > 0)
//      * @param promptInfo
//      * @return
//      */
//     public List<ChatMessage> generateMessages(PromptInfo promptInfo) {
//         List<ChatMessage> chatMessages = new ArrayList<>();
//         if (promptInfo.errorMsg == null) { // round 0
//             chatMessages.add(ChatMessage.ofSystem(createSystemPrompt(promptInfo, promptTemplate.TEMPLATE_INIT_SYSTEM)));
//             chatMessages.add(ChatMessage.of(createUserPrompt(promptInfo, promptTemplate.TEMPLATE_INIT)));
//         } else {
//             chatMessages.add(ChatMessage.of(createUserPrompt(promptInfo, promptTemplate.TEMPLATE_REPAIR)));
//         }
//         return chatMessages;
//     }
//     /**
//      * Generate messages by promptInfo with no errors (generation - round 0) or errors (repair - round > 0)
//      * @param promptInfo
//      * @return
//      */
//     public List<ChatMessage> generateMessages(PromptInfo promptInfo, String templateName) {
//         List<ChatMessage> chatMessages = new ArrayList<>();
//         if (promptInfo.errorMsg == null) { // round 0
//             chatMessages.add(ChatMessage.ofSystem(createSystemPrompt(promptInfo, selectPromptFile(templateName, false).getGenerateSystem())));
//             chatMessages.add(ChatMessage.of(createUserPrompt(promptInfo, selectPromptFile(templateName, false).getGenerate())));
//         } else {
//             processRepair(promptInfo);
//             chatMessages.add(ChatMessage.ofSystem(createSystemPrompt(promptInfo, selectPromptFile(templateName, true).getGenerateSystem())));
//             chatMessages.add(ChatMessage.of(createUserPrompt(promptInfo, selectPromptFile(templateName, true).getGenerate())));
//         }

//         return chatMessages;
//     }
//     public PromptFile selectPromptFile(String templateName, boolean ifRepair) {
//         if (ifRepair) {
//             return getRepairPromptFile(templateName);
//         }
//         return getInitPromptFile(templateName);
//     }

//     private PromptFile getRepairPromptFile(String templateName) {
//         switch (templateName) {
//             case "TESTPILOT":
//                 return PromptFile.testpilot_repair;
//             default:
//                 return PromptFile.chatunitest_repair;
//         }
//     }

//     private PromptFile getInitPromptFile(String templateName) {
//         switch (templateName) {
//             case "TESTPILOT":
//                 return PromptFile.testpilot_init;
//             default:
//                 return PromptFile.chatunitest_init;
//         }
//     }

//     public String createUserPrompt(PromptInfo promptInfo, String templateName) {
//         try {
//             this.promptTemplate.buildDataModel(config, promptInfo);
//             if (templateName.equals(promptTemplate.TEMPLATE_REPAIR)) { // repair process
//                 return promptTemplate.renderTemplate(promptTemplate.TEMPLATE_REPAIR);
//             } else {
//                 return promptTemplate.renderTemplate(templateName);
//             }
//         } catch (Exception e) {
//             throw new RuntimeException("An error occurred while generating the user prompt: " + e);
//         }
//     }

//     public String createSystemPrompt(PromptInfo promptInfo, String templateName) {
//         try {
//             this.promptTemplate.buildDataModel(config, promptInfo);
//             String filename;
//             filename = templateName;
//             return promptTemplate.renderTemplate(filename);
//         } catch (Exception e) {
//             if (e instanceof IOException) {
//                 return "";
//             }
//             throw new RuntimeException("An error occurred while generating the system prompt: " + e);
//         }
//     }



//     public String buildCOT(COT<?> cot) {
//         return "";
//     }

//     public String buildTOT(TOT<?> tot) {
//         return "";
//     }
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
