package com.keshet.unittest.llm;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.config.ModelConfig;

import java.time.Duration;
import java.util.List;

/**
 * 封装一个简单的 LangChain4j 调用类，支持 OpenAI 和 Ollama 模型
 */
public class AskGPTWithLangChain4j {
    private Config config;
    private ChatLanguageModel chatModel;

    public AskGPTWithLangChain4j(Config config) {
        this.config = config;
        this.chatModel = buildChatModel(config);
    }

    private ChatLanguageModel buildChatModel(Config config) {
        ModelConfig modelConfig = config.getModel().getDefaultConfig();
        String apiKey = config.getRandomKey();
        String modelName = modelConfig.getModelName();
        if (modelName.contains("code-llama") ||
                modelName.contains("codeqwen") ||
                modelName.contains("gpt-oss")) {
            return OllamaChatModel.builder()
                    .baseUrl(modelConfig.getUrl() != null ? modelConfig.getUrl() : "http://localhost:11435")
                    .modelName(modelName)
                    .temperature(config.getTemperature())
                    .timeout(Duration.ofSeconds(120))
                    .build();
        } else {
            return OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(modelConfig.getModelName())
                    .baseUrl(modelConfig.getUrl())
                    .temperature(config.getTemperature())
                    .maxTokens(config.getMaxResponseTokens())
                    .timeout(Duration.ofSeconds(60))
                    .maxRetries(5)
                    .logRequests(true)
                    .logResponses(true)
                    .build();
        }
    }

    public Response<AiMessage> chat(List<ChatMessage> chatMessages) {
        try {
            return chatModel.generate(chatMessages);
        } catch (Exception e) {
            config.getLogger().error("In AskGPTWithLangChain4j.chat: " + e);
            return null;
        }
    }
}
