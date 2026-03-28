package com.spring.ai._3mcpserver;

import org.springaicommunity.mcp.security.server.apikey.ApiKey;
import org.springaicommunity.mcp.security.server.apikey.ApiKeyEntityRepository;
import org.springaicommunity.mcp.security.server.apikey.ApiKeyImpl;
import org.springaicommunity.mcp.security.server.apikey.authentication.ApiKeyAuthenticationToken;
import org.springaicommunity.mcp.security.server.apikey.memory.ApiKeyEntityImpl;
import org.springaicommunity.mcp.security.server.apikey.memory.InMemoryApiKeyEntityRepository;
import org.springaicommunity.mcp.security.server.config.McpApiKeyConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class McpSecurityConfig {

    private static final String API_KEY_HEADER = "X-API-Key";
    private static final String API_KEY_ID = "mcp-ai-user";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorization -> authorization
                        .requestMatchers(HttpMethod.OPTIONS).permitAll()  // Allow CORS preflight
                        .anyRequest().authenticated())
                .with(McpApiKeyConfigurer.mcpServerApiKey(), apiKey -> apiKey
                        .headerName(API_KEY_HEADER)
                        .authenticationConverter(inspectorFriendlyApiKeyConverter())
                        .apiKeyRepository(apiKeyRepository()))
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of(HttpMethod.GET.name(), HttpMethod.POST.name(), HttpMethod.OPTIONS.name()));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    AuthenticationConverter inspectorFriendlyApiKeyConverter() {
        return request -> {
            String headerValue = request.getHeader(API_KEY_HEADER);
            if (!StringUtils.hasText(headerValue)) {
                return null;
            }

            // Accept multiple formats:
            // 1. Plain secret: `myApiKey` -> becomes `mcp-ai-user.myApiKey`
            // 2. Full format: `mcp-ai-user.myApiKey` -> stays as is
            // 3. Just ID: `mcp-ai-user` -> INVALID (missing secret part)
            
            String normalizedValue;
            if (headerValue.equals(API_KEY_ID)) {
                // User sent only the ID without secret - this is invalid
                throw new BadCredentialsException("API Key format invalid: received ID only ('" + API_KEY_ID + "'). " +
                        "Expected format: 'secret' or 'id.secret' (e.g., 'myApiKey' or 'mcp-ai-user.myApiKey')");
            } else if (headerValue.contains(".")) {
                // Full format already provided
                normalizedValue = headerValue;
            } else {
                // Plain secret format - add the ID prefix
                normalizedValue = API_KEY_ID + "." + headerValue;
            }
            
            try {
                ApiKey apiKey = ApiKeyImpl.from(normalizedValue);
                return ApiKeyAuthenticationToken.unauthenticated(apiKey);
            } catch (IllegalArgumentException ex) {
                throw new BadCredentialsException("Invalid API Key format: " + ex.getMessage() + 
                        ". Expected: 'secret' or 'id.secret'", ex);
            }
        };
    }

    // Inspector can send either `X-API-Key: myApiKey` or `X-API-Key: mcp-ai-user.myApiKey`.
    // Both formats will be accepted and matched against the repository
    private ApiKeyEntityRepository<?> apiKeyRepository() {
        var apiKey = ApiKeyEntityImpl.builder()
                .name("Test API Key")
                .id(API_KEY_ID)
                .secret("myApiKey")
                .build();
        return new InMemoryApiKeyEntityRepository<>(List.of(apiKey));
    }

}
