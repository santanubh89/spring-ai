package com.spring.ai._5functions;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CityController {

    private final ChatClient chatClient;

    private final ChatOptions chatOptions;

    public CityController(final ChatClient.Builder chatClientBuilder, final WeatherService weatherService) {
        this.chatClient = chatClientBuilder.build();
        this.chatOptions = OpenAiChatOptions.builder().toolCallbacks(
                List.of(FunctionToolCallback.builder("weatherService", weatherService)
                        .description("Retrieves the current weather conditions for the given city")
                        .inputType(WeatherService.Request.class).build())).build();
    }

    @GetMapping
    public String cities(@RequestParam String message) {
        Message systemMessage = new SystemMessage("You are a helpful AI assistant answering questions about cities around the world");
        Message userMessage = new UserMessage(message);
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage), chatOptions);
        return chatClient.prompt(prompt).call().content();
    }

}
