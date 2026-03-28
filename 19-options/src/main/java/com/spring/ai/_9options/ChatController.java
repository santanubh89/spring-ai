package com.spring.ai._9options;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/chat/{topic}")
    public ChatResponse chat(@PathVariable("topic") String jokeTopic) {

        ChatOptions chatOptions = OpenAiChatOptions.builder().model("gpt-5")
                .temperature(1.0).presencePenalty(0.6).maxTokens(150).build();;
        return chatClient
                .prompt().user("Tell me a joke about " + jokeTopic)
                .options(chatOptions)
                .call().chatResponse();
    }

    @GetMapping("/creative")
    public ChatResponse creative() {
        ChatOptions chatOptions = OpenAiChatOptions.builder().model("gpt-4o-mini")
                .temperature(1.0).presencePenalty(0.6).maxTokens(150).build();;
        return chatClient
                .prompt().user("Write a short story about robots.")
                .options(chatOptions)
                .call().chatResponse();
    }

    @GetMapping("/facts")
    public ChatResponse facts() {
        ChatOptions chatOptions = OpenAiChatOptions.builder().model("gpt-4o-mini")
                .temperature(0.1).frequencyPenalty(0.0).maxTokens(150).build();;
        return chatClient
                .prompt().user("What is the capital of France? Provide a factual answer.")
                .options(chatOptions)
                .call().chatResponse();
    }
}
