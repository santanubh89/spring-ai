package com.spring.ai._6vision;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class ChatModal {

    private final ChatClient chatClient;

    public ChatModal(final ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping
    public String chat(@RequestParam String topic) {
        PromptTemplate promptTemplate = new PromptTemplate("Tell me a joke about {topic}");
        promptTemplate.add("topic", topic);
        return chatClient.prompt(promptTemplate.create()).call().content();
    }

}
