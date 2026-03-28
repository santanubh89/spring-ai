package com.spring.ai._1openaiclient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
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

    @GetMapping("/chat-1/{topic}")
    public String generateJoke(@PathVariable("topic") String jokeTopic) {
        String message = "Tell me a joke about "+jokeTopic;
        PromptTemplate promptTemplate = new PromptTemplate(message);
        Prompt prompt = promptTemplate.create(Map.of(
                "topic", jokeTopic
        ));
        return chatClient.prompt(prompt).call().content();
        // return chatClient.prompt().user(message).call().content();
        // return chatClient.prompt(new Prompt(message)).call().content();
    }

    @GetMapping("/chat-2")
    public String generateJoke() {
        Message systemMessage = new SystemMessage("""
                Your primary function is to tell tech jokes.
                If someone asks you for any other type of joke, you should respond that you only know tech jokes.
                """);
        Message userMessage = new UserMessage("Tell me a serious joke about technology");
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        ChatResponse chatResponse = chatClient.prompt(prompt).call().chatResponse();
        Usage tokenUsage = chatResponse.getMetadata().getUsage();
        log.info("Prompt Tokens: {}, Completion Tokens: {}, Total Tokens: {}",
                tokenUsage.getPromptTokens(), tokenUsage.getCompletionTokens(), tokenUsage.getTotalTokens());
        return chatResponse.getResults().get(0).getOutput().getText();
    }

    @GetMapping("/chat-3")
    public String findPopularYoutubeByGenre(@RequestParam(value = "genre", defaultValue = "tech") String genre) {
        String message = """
                List 10 of the most popular YouTubers in {genre} along with their current subscriber count.
                    If you dont know the answer, just say 'I don't know' 
                """;
        PromptTemplate promptTemplate = new PromptTemplate(message);
        Prompt prompt = promptTemplate.create(Map.of("genre", genre));
        ChatResponse response = chatClient.prompt(prompt).call().chatResponse();
        return response.getResults().get(0).getOutput().getText();
    }

    @Value("classpath:/prompts/Youtube.st")
    private Resource youtubePromptResource;

    @GetMapping("/chat-4")
    public String findPopularYoutubeByGenre2(@RequestParam(value = "genre", defaultValue = "tech") String genre) {
        PromptTemplate promptTemplate = new PromptTemplate(youtubePromptResource);
        Prompt prompt = promptTemplate.create(Map.of("genre", genre));
        ChatResponse response = chatClient.prompt(prompt).call().chatResponse();
        return response.getResult().getOutput().getText();
    }

    @GetMapping("/few-shot-prompting")
    public String fewShotPrompting() {
        SystemMessage systemMessage = new SystemMessage("You are an assistant that classifies tweet sentiment as positive, negative, or neutral.");
        UserMessage userMessage = new UserMessage("""
                Tweet: "I love sunny days!"
                Sentiment: Positive
                
                Tweet: "I lost my wallet today"
                Sentiment: Negative
                
                Tweet: "Just had lunch"
                Sentiment: Neutral
                
                Tweet: "Excited for my trip tomorrow"
                Sentiment:
                """);
        return chatClient.prompt(new Prompt(List.of(systemMessage, userMessage))).call().content();
    }

}
