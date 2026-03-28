package com.spring.ai._8advisors.rag;

import com.spring.ai._8advisors.logging.CustomLoggingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class PersonalAssistantResource {

    private final ChatClient chatClient;

    public PersonalAssistantResource(final ChatClient.Builder clientBuilder,
                                     final CustomLoggingAdvisor customLoggingAdvisor,
                                     final ChatMemory chatMemory) {
        this.chatClient = clientBuilder.defaultAdvisors(customLoggingAdvisor,
                MessageChatMemoryAdvisor.builder(chatMemory).build()).build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(value = "cid") String conversationId,
                       @RequestParam(value = "q") String message) {
        return chatClient.prompt(message).user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call().content();
    }

    @GetMapping("/stream")
    public Flux<String> stream(@RequestParam(value = "cid") String conversationId,
                               @RequestParam(value = "q") String message) {
        return chatClient.prompt(message).user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream().content();
    }

}