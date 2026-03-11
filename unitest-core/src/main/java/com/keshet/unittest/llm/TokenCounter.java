package com.keshet.unittest.llm;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.knuddels.jtokkit.api.EncodingRegistry;
import com.knuddels.jtokkit.api.ModelType;

/**
 * CountToken
 * 为了计算错误信息的 token 数量，使用 jtokkit 库来计算 GPT-3.5 Turbo 模型的 token 数量
 */
public class TokenCounter {

    public TokenCounter() {
    }

    public static int countToken(String error_message){
        EncodingRegistry registry = Encodings.newDefaultEncodingRegistry();
        // Get encoding for a specific model via string name
        Encoding encoding = registry.getEncodingForModel(ModelType.GPT_3_5_TURBO);
        int tokenCount = encoding.countTokens(error_message);
        return tokenCount;
    }
}
