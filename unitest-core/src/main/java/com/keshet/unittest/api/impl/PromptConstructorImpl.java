package com.keshet.unittest.api.impl;

import lombok.Data;
import com.keshet.unittest.api.PromptConstructor;
import com.keshet.unittest.config.Config;
//import zju.cst.aces.dto.ChatMessage;
import com.keshet.unittest.dto.ClassInfo;
import com.keshet.unittest.dto.MethodInfo;
import com.keshet.unittest.dto.PromptInfo;
import com.keshet.unittest.prompt.PromptGenerator;
import com.keshet.unittest.runner.AbstractRunner;
import com.keshet.unittest.llm.TokenCounter;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;

import java.io.IOException;
import java.util.List;

/**
 * prompt构造器，负责根据提供的类信息和方法信息构造PromptInfo对象，使用PromptGenerator生成ChatMessage列表
 * 还负责统计生成的Prompt的Token数量，并判断是否超过最大Token限制
 */
@Data
public class PromptConstructorImpl implements PromptConstructor {

    Config config;
    PromptInfo promptInfo;
    List<ChatMessage> chatMessages;
    int tokenCount = 0;
    String testName;
    String fullTestName;
    static final String separator = "_";

    public PromptConstructorImpl(Config config) {
        this.config = config;
    }

    @Override
    public List<ChatMessage> generate() {
        try {
            if (promptInfo == null) {
                throw new RuntimeException("PromptInfo is null, you need to initialize it first.");
            }

            this.chatMessages = new PromptGenerator(config).generateMessages(promptInfo,config.phaseType);
            countToken();
            return this.chatMessages;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void setPromptInfoWithDep(ClassInfo classInfo, MethodInfo methodInfo) throws IOException {
        this.promptInfo = AbstractRunner.generatePromptInfoWithDep(config, classInfo, methodInfo);
    }

    public void setPromptInfoWithoutDep(ClassInfo classInfo, MethodInfo methodInfo) throws IOException {
        this.promptInfo = AbstractRunner.generatePromptInfoWithoutDep(config, classInfo, methodInfo);
    }

    public void setFullTestName(String fullTestName) {
        this.fullTestName = fullTestName;
        this.testName = fullTestName.substring(fullTestName.lastIndexOf(".") + 1);
        this.promptInfo.setFullTestName(this.fullTestName);
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public void countToken() {
        // for (ChatMessage p : chatMessages) {
        //     this.tokenCount += TokenCounter.countToken(p.getContent());
        // }
        for (ChatMessage p : chatMessages) {
            String content = "";
            if (p instanceof UserMessage) {
                content = ((UserMessage) p).singleText();
            } else if (p instanceof SystemMessage) {
                content = ((SystemMessage) p).text();
            } else if (p instanceof AiMessage) {
                content = ((AiMessage) p).text();
            }
            this.tokenCount += TokenCounter.countToken(content);
        }
    }

    public boolean isExceedMaxTokens() {
        if (this.tokenCount > config.maxPromptTokens) {
            return true;
        } else {
            return false;
        }
    }
}
