package com.keshet.unittest.api.impl;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.output.Response;
import lombok.Data;
import com.keshet.unittest.api.Repairer;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.dto.PromptInfo;

import static com.keshet.unittest.runner.AbstractRunner.*;
import static com.keshet.unittest.api.impl.ChatGenerator.*;

/**
 * 实现了Repair接口，负责修复生成的测试代码
 * 包括基于规则的修复和基于LLM的修复
 */
@Data
public class RepairerImpl implements Repairer {

    Config config;
    PromptConstructorImpl promptConstructorImpl;
    boolean success = false;

    public RepairerImpl(Config config, PromptConstructorImpl promptConstructorImpl) {
        this.config = config;
        this.promptConstructorImpl = promptConstructorImpl;
    }

    @Override
    public String ruleBasedRepair(String code) {
        code = changeTestName(code, promptConstructorImpl.getTestName());
        code = repairPackage(code, promptConstructorImpl.getPromptInfo().getClassInfo().getPackageName());
        code = repairImports(code, promptConstructorImpl.getPromptInfo().getClassInfo().getImports());
        return code;
    }

    @Override
    public String LLMBasedRepair(String code, int rounds) {
        PromptInfo promptInfo = promptConstructorImpl.getPromptInfo();
        promptInfo.setUnitTest(code);
        if (runTest(config, promptConstructorImpl.getFullTestName(), promptInfo, rounds)) {
            this.success = true;
            return code;
        }

        promptConstructorImpl.generate();
        if (promptConstructorImpl.isExceedMaxTokens()) {
            config.getLogger().error("Exceed max prompt tokens: " + promptInfo.methodInfo.methodName + " Skipped.");
            return code;
        }
        Response<AiMessage> response = ChatGenerator.chat(config, promptConstructorImpl.getChatMessages());
//        String content = chat(config, promptConstructorImpl.getChatMessages());
        String content = response.content().text();
        String newcode = extractCode(content);
        if (newcode.isEmpty()) {
            config.getLogger().warn("Test for method < " + promptInfo.methodInfo.methodName + " > extract code failed");
            return code;
        } else {
            return newcode;
        }
    }

    @Override
    public String LLMBasedRepair(String code) {
        PromptInfo promptInfo = promptConstructorImpl.getPromptInfo();
        promptInfo.setUnitTest(code);
        if (runTest(config, promptConstructorImpl.getFullTestName(), promptInfo, 0)) {
            config.getLogger().info("Test for method < " + promptInfo.methodInfo.methodName + " > doesn't need repair");
            return code;
        }

        promptConstructorImpl.generate();
        if (promptConstructorImpl.isExceedMaxTokens()) {
            config.getLogger().error("Exceed max prompt tokens: " + promptInfo.methodInfo.methodName + " Skipped.");
            return code;
        }
        Response<AiMessage> response = ChatGenerator.chat(config, promptConstructorImpl.getChatMessages());
//        String content = chat(config, promptConstructorImpl.getChatMessages());
        String content = response.content().text();
//        String content = chat(config, promptConstructorImpl.getChatMessages());
        String newcode = extractCode(content);
        if (newcode.isEmpty()) {
            config.getLogger().warn("Test for method < " + promptInfo.methodInfo.methodName + " > extract code failed");
            return code;
        } else {
            return newcode;
        }
    }
}
// package zju.cst.aces.api.impl;

// import lombok.Data;
// import zju.cst.aces.api.Repair;
// import zju.cst.aces.api.config.Config;
// import zju.cst.aces.dto.ChatResponse;
// import zju.cst.aces.dto.PromptInfo;

// import static zju.cst.aces.runner.AbstractRunner.*;
// import static zju.cst.aces.api.impl.ChatGenerator.*;

// @Data
// public class RepairImpl implements Repair {

//     Config config;

//     PromptConstructorImpl promptConstructorImpl;

//     boolean success = false;

//     public RepairImpl(Config config, PromptConstructorImpl promptConstructorImpl) {
//         this.config = config;
//         this.promptConstructorImpl = promptConstructorImpl;
//     }

//     @Override
//     public String ruleBasedRepair(String code) {
//         code = changeTestName(code, promptConstructorImpl.getTestName());
//         code = repairPackage(code, promptConstructorImpl.getPromptInfo().getClassInfo().getPackageName());
//         code = repairImports(code, promptConstructorImpl.getPromptInfo().getClassInfo().getImports());
//         return code;
//     }

//     @Override
//     public String LLMBasedRepair(String code, int rounds) {
//         PromptInfo promptInfo = promptConstructorImpl.getPromptInfo();
//         promptInfo.setUnitTest(code);
//         String fullClassName = promptInfo.getClassInfo().getPackageName() + "." + promptInfo.getClassInfo().getClassName();
//         if (runTest(config, promptConstructorImpl.getFullTestName(), promptInfo, rounds)) {
//             this.success = true;
//             return code;
//         }

//         promptConstructorImpl.generate();
//         if (promptConstructorImpl.isExceedMaxTokens()) {
//             config.getLogger().error("Exceed max prompt tokens: " + promptInfo.methodInfo.methodName + " Skipped.");
//             return code;
//         }
//         ChatResponse response = chat(config, promptConstructorImpl.getChatMessages());
//         String newcode = extractCodeByResponse(response);
//         if (newcode.isEmpty()) {
//             config.getLogger().warn("Test for method < " + promptInfo.methodInfo.methodName + " > extract code failed");
//             return code;
//         } else {
//             return newcode;
//         }
//     }

//     @Override
//     public String LLMBasedRepair(String code) {
//         PromptInfo promptInfo = promptConstructorImpl.getPromptInfo();
//         promptInfo.setUnitTest(code);
//         String fullClassName = promptInfo.getClassInfo().getPackageName() + "." + promptInfo.getClassInfo().getClassName();
//         if (runTest(config, promptConstructorImpl.getFullTestName(), promptInfo, 0)) {
//             config.getLogger().info("Test for method < " + promptInfo.methodInfo.methodName + " > doesn't need repair");
//             return code;
//         }

//         promptConstructorImpl.generate();

//         if (promptConstructorImpl.isExceedMaxTokens()) {
//             config.getLogger().error("Exceed max prompt tokens: " + promptInfo.methodInfo.methodName + " Skipped.");
//             return code;
//         }
//         ChatResponse response = chat(config, promptConstructorImpl.getChatMessages());
//         String newcode = extractCodeByResponse(response);
//         if (newcode.isEmpty()) {
//             config.getLogger().warn("Test for method < " + promptInfo.methodInfo.methodName + " > extract code failed");
//             return code;
//         } else {
//             return newcode;
//         }
//     }
// }
