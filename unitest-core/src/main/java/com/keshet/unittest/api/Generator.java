package com.keshet.unittest.api;

//import zju.cst.aces.dto.ChatMessage;
import dev.langchain4j.data.message.ChatMessage;

import java.util.List;

public interface Generator {

    String generate(List<ChatMessage> chatMessages);

}
