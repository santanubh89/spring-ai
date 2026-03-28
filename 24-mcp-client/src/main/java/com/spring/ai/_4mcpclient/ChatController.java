package com.spring.ai._4mcpclient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final ChatOptions chatOptions;

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    public ChatController(ChatClient.Builder chatClientBuilder, ObjectProvider<ToolCallbackProvider> toolCallbackProvider) {
        ToolCallbackProvider provider = toolCallbackProvider.getIfAvailable();
        ChatOptions options = null;

        if (provider != null) {
            Arrays.stream(provider.getToolCallbacks()).forEach(toolCallback -> {
                ToolDefinition toolDefinition = toolCallback.getToolDefinition();
                logger.info("Tool: {}:{}", toolDefinition.name(), toolDefinition.description());
            });
            options = OpenAiChatOptions.builder().toolCallbacks(Arrays.asList(provider.getToolCallbacks())).build();
            logger.info("Registered {} MCP tool callback(s) for chat requests", provider.getToolCallbacks().length);
        } else {
            logger.warn("No ToolCallbackProvider available. Chat will run without MCP tools.");
        }

        this.chatClient = chatClientBuilder.build();
        this.chatOptions = options;
    }

    // http://localhost:8080/chat?q=I%20need%20to%20travel%20to%20New%20York
    // http://localhost:8080/chat?q=Tell%20me%20how%20is%20the%20current%20weather%20in%20Kolkata
    @GetMapping("/chat")
    public String chat(@RequestParam("q") String message) {
        SystemMessage system = new SystemMessage("You are a helpful assistant. Use tools when needed for real-time or external data.");
        UserMessage user = new UserMessage(message);
        if (this.chatOptions != null) {
            Prompt prompt = new Prompt(List.of(system, user), this.chatOptions);
            return this.chatClient.prompt(prompt).call().content();
        }
        return this.chatClient.prompt(new Prompt(List.of(system, user))).call().content();
    }

}
