package com.spring.ai._2compactchatmemory.controller;

import com.spring.ai._2compactchatmemory.config.CompactingChatMemoryAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/compact")
public class CompactingChatMemoryController {

    private final ChatClient chatClient;
    private final CompactingChatMemoryAdvisor compactingAdvisor;

    public CompactingChatMemoryController(ChatClient.Builder builder, CompactingChatMemoryAdvisor compactingAdvisor) {
        this.compactingAdvisor = compactingAdvisor;
        this.chatClient = builder
                .defaultAdvisors(compactingAdvisor)
                .build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/trigger")
    public String triggerCompact() {
        return compactingAdvisor.compact();
    }

    @GetMapping("/clear")
    public String clearMemory() {
        return compactingAdvisor.clear();
    }
}