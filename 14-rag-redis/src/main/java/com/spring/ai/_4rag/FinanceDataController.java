package com.spring.ai._4rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FinanceDataController {

    private final ChatClient chatClient;

    public FinanceDataController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore).build();
        this.chatClient = chatClientBuilder.defaultAdvisors(questionAnswerAdvisor).build();
    }

    /*
    http://localhost:8080?query=How did the federal reserve's recent interest rate cut impact various asset classes according to the analysis?
     */
    @GetMapping
    public String getInfo(@RequestParam String query) {
        return chatClient.prompt().user(query).call().content();
    }

}