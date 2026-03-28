package com.spring.ai._2compactchatmemory.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "compact.memory")
public record CompactingMemoryProperties(int maxMessages, int compactThreshold, int messagesToCompact) {}