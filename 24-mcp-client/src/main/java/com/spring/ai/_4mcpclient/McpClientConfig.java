package com.spring.ai._4mcpclient;

import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import org.springframework.ai.mcp.customizer.McpClientCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class McpClientConfig {

    @Bean
    McpClientCustomizer<HttpClientStreamableHttpTransport.Builder> mcpApiKeyCustomizer(
            @Value("${mcp.api-key:}") String apiKey,
            @Value("${mcp.api-key-header:X-API-Key}") String apiKeyHeader) {

        return (connectionName, builder) -> {
            if (!StringUtils.hasText(apiKey)) {
                return;
            }
            builder.customizeRequest(requestBuilder -> requestBuilder.header(apiKeyHeader, apiKey));
        };
    }

}

