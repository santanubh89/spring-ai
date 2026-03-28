package com.spring.ai._8advisors.memory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Repository
@ConditionalOnProperty(name = "chat.memory.type", havingValue = "redis", matchIfMissing = false)
public class RedisChatMemoryRepository implements ChatMemoryRepository {

    private static final Logger log = LoggerFactory.getLogger(RedisChatMemoryRepository.class);
    private static final String CONVERSATION_KEY_PREFIX = "chat:conversation:";
    private static final String CONVERSATION_IDS_KEY = "chat:conversation:ids";

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final long messageTTLSeconds;

    public RedisChatMemoryRepository(RedisTemplate<String, String> redisTemplate,
                                     ObjectMapper objectMapper,
                                     RedisConfig redisConfig) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.messageTTLSeconds = redisConfig.getMessageTTLSeconds();
        //log.info("RedisChatMemoryRepository initialized with TTL: {} seconds", messageTTLSeconds);
    }

    @Override
    public List<String> findConversationIds() {
        try {
            Set<String> ids = redisTemplate.opsForSet().members(CONVERSATION_IDS_KEY);
            List<String> conversationIds = ids != null ? new ArrayList<>(ids) : new ArrayList<>();
            //log.info("findConversationIds::conversationIds {}", conversationIds);
            return conversationIds;
        } catch (Exception e) {
            log.error("Error retrieving conversation IDs from Redis", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        try {
            String redisKey = CONVERSATION_KEY_PREFIX + conversationId;
            List<String> messageJsons = redisTemplate.opsForList().range(redisKey, 0, -1);
            
            List<Message> messages = new ArrayList<>();
            if (messageJsons != null && !messageJsons.isEmpty()) {
                for (String messageJson : messageJsons) {
                    try {
                        Message message = deserializeMessage(messageJson);
                        messages.add(message);
                    } catch (IOException e) {
                        log.error("Error deserializing message from Redis: {}", messageJson, e);
                    }
                }
            }
            //log.info("findByConversationId::conversationId: {}, message count: {}", conversationId, messages.size());
            return messages;
        } catch (Exception e) {
            log.error("Error retrieving messages for conversation: {}", conversationId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        try {
            String redisKey = CONVERSATION_KEY_PREFIX + conversationId;
            
            redisTemplate.opsForSet().add(CONVERSATION_IDS_KEY, conversationId);
            redisTemplate.delete(redisKey);
            
            for (Message message : messages) {
                try {
                    String messageJson = serializeMessage(message);
                    redisTemplate.opsForList().rightPush(redisKey, messageJson);
                } catch (IOException e) {
                    log.error("Error serializing message: {}", message, e);
                }
            }
            
            redisTemplate.expire(redisKey, messageTTLSeconds, TimeUnit.SECONDS);
            
            //log.info("saveAll::conversationId {}, message count {}", conversationId, messages.size());
        } catch (Exception e) {
            log.error("Error saving messages for conversation: {}", conversationId, e);
        }
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        try {
            String redisKey = CONVERSATION_KEY_PREFIX + conversationId;
            
            // Remove from conversation IDs set
            redisTemplate.opsForSet().remove(CONVERSATION_IDS_KEY, conversationId);
            
            // Delete the conversation data
            redisTemplate.delete(redisKey);
            
            //log.info("deleteByConversationId::conversationId {}", conversationId);
        } catch (Exception e) {
            log.error("Error deleting conversation: {}", conversationId, e);
        }
    }

    /**
     * Serializes a Message object to JSON string
     */
    private String serializeMessage(Message message) throws IOException {
        MessageDTO dto = new MessageDTO(
            message.getMessageType().name(),
            message.getText()
        );
        return objectMapper.writeValueAsString(dto);
    }

    /**
     * Deserializes a JSON string to a Message object
     */
    private Message deserializeMessage(String json) throws IOException {
        MessageDTO dto = objectMapper.readValue(json, MessageDTO.class);
        MessageType messageType = MessageType.valueOf(dto.getType());
        
        if (messageType == MessageType.USER) {
            return new UserMessage(dto.getContent());
        } else if (messageType == MessageType.ASSISTANT) {
            return new AssistantMessage(dto.getContent());
        } else {
            throw new IllegalArgumentException("Unsupported message type: " + messageType);
        }
    }

    /**
     * DTO for serializing/deserializing messages to/from JSON
     */
    public static class MessageDTO {
        public String type;
        public String content;

        public MessageDTO() {}

        public MessageDTO(String type, String content) {
            this.type = type;
            this.content = content;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}

