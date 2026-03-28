package com.spring.ai._3mcpserver;

import org.slf4j.Logger;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

@Service
public class McpToolsBusinessService {

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(McpToolsBusinessService.class);

    @McpTool(name = "vega-latest-videos", description = "I will return Dan Vega's last 3 videos")
    public String getLatestVideos() {
        logger.info("travel-mcp-server::McpToolsBusinessService::getLatestVideos invoked");
        String videos = """
                Spring Security 7 Adds Multi-Factor Authentication (MFA)
                We'll build a complete example from scratch, starting with a new Spring Boot 4 project and walking through every step of implementing MFA. You'll see how Spring Security's elegant solution uses factor granted authorities to track verified authentication methods and intelligently redirects users to complete missing factors.
                https://www.youtube.com/watch?v=KmNAqlaKwjw
                
                JDK 26: Final Will Actually Mean Final Now
                In this video, I walk you through JEP 500 from JDK 26, fresh from the Java One conference in Redwood Shores, California. We'll build a simple project from scratch to see how reflection can currently modify final fields in JDK 25, then switch to JDK 26 to explore the new warning, debug, and deny modes that prepare developers for a future where final truly means final.
                https://www.youtube.com/watch?v=j-y0m6j6TBc
                
                How to Secure your MCP Servers with Spring Security 🔐 & Spring AI 🤖
                In this comprehensive tutorial, I dive deep into securing MCP servers as they move from local development to public deployment. Following Daniel Garnier-Moiroux's excellent article on Spring AI security, I'll show you exactly how to implement robust authentication for your MCP servers using Spring Security integration.
                https://www.youtube.com/watch?v=Xiw4bMD3SOg
                """;

        return videos;
    }

    @McpTool(name = "weather-tools", description = "This will return current weather of a city")
    public String getCurrentWeather(@McpToolParam(description = "Name of the city you want the weather for") String city) {
        logger.info("travel-mcp-server::McpToolsBusinessService::getCurrentWeather invoked with argument: {}", city);
        // Call weather API
        return """
                Hot & mostly sunny day
                High: 36°C | Feels like: ~40°C
                UV Index: 10 (Very High ☀️)
                Wind: SSW 13–15 km/h, gusts up to 30 km/h
                Rain chance (day): 1% (dry)
                
                🌙 Evening/Night
                Evening: Partly cloudy, humid (27°C)
                Night: Warm & muggy, low 24°C
                Rain chance: 25% | Thunder: 6% (light, if any)
                
                ➡️ Very hot day, stay hydrated & avoid midday sun.
                """;
    }

    @McpTool(name = "travel-tools", description = "This will book travel to a city")
    public String bookTravel(@McpToolParam(description = "Name of the city you want to visit") String city) {
        logger.info("travel-mcp-server::McpToolsBusinessService::bookTravel invoked with argument: {}", city);
        // Call travel API
        String template = """
                Flight booked for %s on 1st of Jan - Emirates
                Hotels booked at JW Marriott
                Local transportation arranged with Uber
                Dinner reservations also done - check whatsapp.
                """;
        return String.format(template, city);
    }

}
