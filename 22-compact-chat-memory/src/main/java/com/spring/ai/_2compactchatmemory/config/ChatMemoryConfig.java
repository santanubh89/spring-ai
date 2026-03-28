package com.spring.ai._2compactchatmemory.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@EnableConfigurationProperties(CompactingMemoryProperties.class)
public class ChatMemoryConfig {

    private final ChatMemoryRepository chatMemoryRepository;

    public ChatMemoryConfig(ChatMemoryRepository chatMemoryRepository) {
        this.chatMemoryRepository = chatMemoryRepository;
    }

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().chatMemoryRepository(chatMemoryRepository).maxMessages(10).build();
    }

    @Bean
    public ChatMemory compactingChatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(20).build();
    }

    @Bean
    @Primary
    public ChatModel primaryChatModel(OpenAiChatModel openAiChatModel) {
        return openAiChatModel;
    }

    @Bean
    @Qualifier("geminiChatModel")
    public ChatModel geminiChatModel(GoogleGenAiChatModel googleGenAiChatModel) {
        return googleGenAiChatModel;
    }

    @Bean
    public CompactingChatMemoryAdvisor compactingChatMemoryAdvisor(
            ChatMemory compactingChatMemory,
            @Qualifier("geminiChatModel") ChatModel geminiChatModel,
            CompactingMemoryProperties properties) {
        return new CompactingChatMemoryAdvisor(
                compactingChatMemory,
                geminiChatModel,  // Use Gemini for cost-effective summarization
                properties.maxMessages(),
                properties.compactThreshold(),
                properties.messagesToCompact()
        );
    }

}