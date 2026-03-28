package com.spring.ai._8advisors.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.sql.Timestamp;
import java.util.Date;

@Component
public class CustomLoggingAdvisor implements CallAdvisor, StreamAdvisor {

    public static final Logger log = LoggerFactory.getLogger(CustomLoggingAdvisor.class);

    private final LogRepository logRepository;

    public CustomLoggingAdvisor(final LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        log.info("Chat Request: {}", chatClientRequest);
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);
        LogObject logObject = buildLogObject(chatClientRequest, chatClientResponse);
        logRepository.save(logObject);
        log.info("Chat Response: {}", chatClientResponse.chatResponse().getResult().getOutput().getText());
        return chatClientResponse;
    }

    private static LogObject buildLogObject(ChatClientRequest chatClientRequest, ChatClientResponse chatClientResponse) {
        Usage usage = chatClientResponse.chatResponse().getMetadata().getUsage();
        return LogObject.builder()
                .messageId(chatClientResponse.chatResponse().getMetadata().getId())
                .conversationId(String.valueOf(chatClientResponse.context().get(ChatMemory.CONVERSATION_ID)))
                .userMessage(chatClientRequest.prompt().getUserMessage().getText())
                .inputToken(usage.getPromptTokens())
                .outputToken(usage.getCompletionTokens())
                .totalToken(usage.getTotalTokens())
                .timestamp(new Date())
                .build();
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        log.info("Chat Request: {}", chatClientRequest);
        Flux<ChatClientResponse> chatClientResponse = streamAdvisorChain.nextStream(chatClientRequest);
        log.info("Chat Response: {}", chatClientResponse);
        return chatClientResponse;
    }

    @Override
    public String getName() {
        return "CustomLoggingAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }


}