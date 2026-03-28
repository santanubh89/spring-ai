package com.spring.ai._1conversationalhistory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatClient chatClient;

    private final ChatMemory chatMemory;

    public ChatController(ChatClient.Builder chatClientBuilder,
                          ChatMemory chatMemory) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
        this.chatMemory = chatMemory;
    }

    @GetMapping("/{conversationId}")
    public String chat(@PathVariable String conversationId, @RequestParam("q") String message) {
        return chatClient.prompt().user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call().content();
    }

    @GetMapping("/messages/{conversationId}")
    public String listMessages(@PathVariable String conversationId) {
        return this.chatMemory.get(conversationId).stream()
                .map(m -> String.format("%s: %s<br />", m.getMessageType(), m.getText()))
                .reduce((a, b) -> a + "\n" + b)
                .orElse("No messages found for conversation ID: " + conversationId);
    }

}