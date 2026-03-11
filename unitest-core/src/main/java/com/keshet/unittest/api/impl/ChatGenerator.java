package com.keshet.unittest.api.impl;

import dev.langchain4j.data.message.AiMessage;
import com.keshet.unittest.api.Generator;
import com.keshet.unittest.config.Config;
// import zju.cst.aces.dto.ChatMessage;
// import zju.cst.aces.dto.ChatResponse;
//import zju.cst.aces.util.AskGPT;
import com.keshet.unittest.llm.AskGPTWithLangChain4j;
import com.keshet.unittest.util.code.CodeExtractor;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.output.Response;

import java.util.List;

/**
 * 实现了Generate接口，负责生成代码
 * 使用AskGPTWithLangChain4j类来与GPT模型进行交互，并使用CodeExtractor类从GPT的响应中提取代码
 */
public class ChatGenerator implements Generator {

    Config config;

    public ChatGenerator(Config config) {
        this.config = config;
    }

    @Override
    public String generate(List<ChatMessage> chatMessages) {
        Response<AiMessage> response = chat(config, chatMessages);
        return extractCode(response.content().text());
    }

    public static Response<AiMessage> chat(Config config, List<ChatMessage> chatMessages) {
        Response<AiMessage> response = new AskGPTWithLangChain4j(config).chat(chatMessages);
        if (response == null) {
            throw new RuntimeException("Response is null, failed to get response.");
        }
        return response;
    }


    public static String extractCode(String content){
        return new CodeExtractor(content).getExtractedCode();
    }

}
