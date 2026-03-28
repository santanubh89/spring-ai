package com.spring.ai._5mcpelicitationclient;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

@Component
public class ElicitationHandler {

    private static final Logger log = LoggerFactory.getLogger(ElicitationHandler.class);

    public ElicitationHandler() {
        log.info("Elicitation handler initialized");
    }

    private final Scanner scanner = new Scanner(System.in);

    @McpElicitation(clients = {"coffee-order-client"})
    public McpSchema.ElicitResult handleElicitation(McpSchema.ElicitRequest request) {
        log.info("Inside ElicitationHandler::handleElicitation");
        System.out.println("\n=== " + request.message() + " ===\n");
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> properties = (Map<String, Object>) request.requestedSchema().get("properties");
        for (String field : properties.keySet()) {
            System.out.println("Please enter " + field + ": ");
            String value = scanner.nextLine();
            data.put(field, value);
        }
        return new McpSchema.ElicitResult(McpSchema.ElicitResult.Action.ACCEPT, data);
    }

}
