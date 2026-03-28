package com.spring.ai._2multiplellm;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MultiLLMChatController {

    private final String DEFAULT_PROMPT = "Tell me a joke about Java.";

    private final ChatClient openAIChatClient;

    private final ChatClient geminiChatClient;

    private final ChatClient anthropicChatClient;

    public MultiLLMChatController(@Qualifier("openAIChatClient") ChatClient anthropicChatClient,
                                  @Qualifier("geminiChatClient") ChatClient openAIChatClient,
                                  @Qualifier("anthropicChatClient") ChatClient geminiChatClient) {
        this.openAIChatClient = openAIChatClient;
        this.geminiChatClient = geminiChatClient;
        this.anthropicChatClient = anthropicChatClient;
    }

    @GetMapping("/openai")
    public String chatWithOpenAI(@RequestParam(name = "q", defaultValue = DEFAULT_PROMPT) String query) {
        return openAIChatClient.prompt(query).call().content();
    }

    @GetMapping("/gemini")
    public String chatWithGemini(@RequestParam(name = "q", defaultValue = DEFAULT_PROMPT) String query) {
        return geminiChatClient.prompt(query).call().content();
    }

    @GetMapping("/anthropic")
    public String chatWithAnthropic(@RequestParam(name = "q", defaultValue = DEFAULT_PROMPT) String query) {
        return anthropicChatClient.prompt(query).call().content();
    }

}