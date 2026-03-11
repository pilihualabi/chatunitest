import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.time.Duration;

/**
 * 简单测试 LangChain4j + Ollama 连接
 */
public class SimpleLangChain4jOllamaTest {

    public static void main(String[] args) {
        System.out.println("=== Testing LangChain4j + Ollama ===\n");

        try {
            // 1. 构建 Ollama 模型
            System.out.println("1. Building OllamaChatModel...");
            ChatLanguageModel model = OllamaChatModel.builder()
                    .baseUrl("http://localhost:11435")
                    .modelName("gpt-oss:20b")
                    .temperature(0.5)
                    .timeout(Duration.ofSeconds(120))
                    .build();
            System.out.println("   ✓ Model built successfully\n");

            // 2. 测试简单调用
            System.out.println("2. Testing simple generation...");
            String prompt = "Say 'Hello World' in one sentence.";
            System.out.println("   Prompt: " + prompt);

            long startTime = System.currentTimeMillis();
            String response = model.generate(prompt);
            long endTime = System.currentTimeMillis();

            System.out.println("   Response: " + response);
            System.out.println("   Time: " + (endTime - startTime) + " ms");
            System.out.println("   ✓ Generation successful\n");

            // 3. 测试代码生成
            System.out.println("3. Testing code generation...");
            String codePrompt = "Write a simple Java method that adds two integers. Only return the method code.";
            System.out.println("   Prompt: " + codePrompt);

            startTime = System.currentTimeMillis();
            String codeResponse = model.generate(codePrompt);
            endTime = System.currentTimeMillis();

            System.out.println("   Response:\n" + codeResponse);
            System.out.println("   Time: " + (endTime - startTime) + " ms");
            System.out.println("   ✓ Code generation successful\n");

            System.out.println("=== All tests passed! ===");

        } catch (Exception e) {
            System.err.println("\n✗ Test failed with error:");
            System.err.println("Error type: " + e.getClass().getName());
            System.err.println("Error message: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
