package com.spring.ai._8advisors.rag;

import com.spring.ai._8advisors.logging.CustomLoggingAdvisor;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class SpringAssistantResource {

    private final ChatClient chatClient;

    private final VectorStore vectorStore;

    @Value("classpath:/prompts/spring-boot-reference.st")
    private Resource springPromptTemplate;

    public SpringAssistantResource(final ChatClient.Builder clientBuilder,
                                   final VectorStore vectorStore,
                                   final ChatMemory chatMemory,
                                   final CustomLoggingAdvisor customLoggingAdvisor) {
        this.chatClient = clientBuilder
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).order(0).build(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build(), customLoggingAdvisor).build();
        this.vectorStore = vectorStore;
    }

    @GetMapping("/spring/chat")
    public String chatRag(@RequestParam(value = "cid", required = true) String conversationId,
                       @RequestParam(value = "q", required = false, defaultValue = "What is Spring Boot") String message) {
        return chatClient.prompt(createPrompt(message)).user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call().content();
    }

    @GetMapping("/spring/stream")
    public Flux<String> streamRag(@RequestParam(value = "cid", required = true) String conversationId,
                               @RequestParam(value = "q", required = false, defaultValue = "What is Spring Boot") String message) {
        return chatClient.prompt(createPrompt(message)).user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream().content();
    }

    private @NonNull Prompt createPrompt(String message) {
        PromptTemplate promptTemplate = new PromptTemplate(springPromptTemplate);
        Map<String, Object> promptParameters = new HashMap<>();
        promptParameters.put("input", message);
        promptParameters.put("documents", getContext(message));
        return promptTemplate.create(promptParameters);
    }

    private String getContext(String message) {
        List<Document> similarDocuments = vectorStore.similaritySearch(SearchRequest.builder().query(message).topK(3).build());
        List<String> similarDocumentList = similarDocuments.stream().map(Document::getText).collect(Collectors.toList());
        return String.join("\n", similarDocumentList);
    }
}