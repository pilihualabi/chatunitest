package com.keshet.unittest.dto;

import dev.langchain4j.data.message.ChatMessage;
import lombok.Data;

import java.util.List;

/**
 * RoundRecord用于记录每一轮与语言模型的交互信息，包括提示、响应、代码生成情况和错误信息等。它包含以下字段：
 */
@Data
public class RoundRecord {
    public int attempt;
    public int round;
    public List<ChatMessage> prompt;
    public String response;
    public int promptToken;
    public int responseToken;
    public boolean hasCode;
    public String code;
    public boolean hasError;
    public TestMessage errorMsg;

    public RoundRecord(int round) {
        this.round = round;
    }
}
