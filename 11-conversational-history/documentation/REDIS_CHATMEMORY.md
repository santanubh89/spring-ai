# Redis ChatMemoryRepository Implementation

This module implements a Redis-based `ChatMemoryRepository` for storing conversation history in Spring AI applications.

## Overview

The `RedisChatMemoryRepository` provides a distributed, persistent chat memory storage using Redis, making it suitable for:
- Multi-instance deployments
- Persistent conversation history
- Scalable chat applications
- Automatic message expiration (TTL)

## Architecture

### Components

1. **RedisChatMemoryRepository**: Main implementation of `ChatMemoryRepository` using Redis
2. **RedisConfig**: Spring configuration for Redis connection and beans
3. **InMemoryChatMemoryRepository**: Default fallback implementation for non-Redis deployments

### Key Features

- **Distributed Storage**: Conversations are stored in Redis, accessible across multiple application instances
- **JSON Serialization**: Messages are serialized to JSON format for flexible storage
- **TTL Support**: Automatic expiration of old conversations (default 1 hour)
- **Conditional Configuration**: Redis is used only when `chat.memory.type=redis` is set
- **Error Handling**: Graceful error handling with logging
- **Message Support**: Supports USER and ASSISTANT message types

## Configuration

### Dependencies

The following dependencies are added to `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
</dependency>
```

### Application Properties

Configure Redis in `application.properties`:

```properties
# Enable Redis-based chat memory
chat.memory.type=redis

# Redis Connection
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.database=0
# spring.redis.password=your_password (optional)

# Message TTL (seconds) - Default 1 hour
chat.memory.ttl.seconds=3600
```

### Alternative: In-Memory Storage

To use in-memory storage instead of Redis, set:

```properties
chat.memory.type=in-memory
```

Or simply omit `chat.memory.type`, and the system will use `InMemoryChatMemoryRepository`.

## Running Redis

### Using Docker

```bash
# Simple Redis container
docker run -d --name redis -p 6379:6379 redis:latest

# With password
docker run -d --name redis -p 6379:6379 redis:latest redis-server --requirepass your_password

# Redis with persistence
docker run -d --name redis -p 6379:6379 redis:latest redis-server --appendonly yes
```

### Using Docker Compose

Create a `docker-compose.yml`:

```yaml
version: '3'

services:
  redis:
    image: redis:latest
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    command: redis-server --appendonly yes

volumes:
  redis_data:
```

Then run:

```bash
docker-compose up -d
```

## Usage

### API Endpoints

The `com.spring.ai._7promptcaching.ChatController` provides endpoints for chat interactions:

```bash
# Chat with conversation memory
curl "http://localhost:8080?conversationId=user123&message=Hello"

# Response will use previous conversation context
curl "http://localhost:8080?conversationId=user123&message=What did we discuss earlier?"
```

### Example Conversation Flow

1. **First Message**:
   ```
   POST /chat?conversationId=user123&message=What is Spring AI?
   Response: "Spring AI is a framework..."
   ```

2. **Follow-up Message** (with memory):
   ```
   POST /chat?conversationId=user123&message=Tell me more about its features
   Response: (Uses context from first message)
   ```

## Redis Data Structure

Messages are stored in Redis using the following structure:

```
Key: chat:conversation:{conversationId}
Type: LIST
Value: [MessageDTO, MessageDTO, ...]

Example:
chat:conversation:user123 → [
  {"type": "USER", "content": "Hello"},
  {"type": "ASSISTANT", "content": "Hi there!"},
  ...
]
```

The conversation IDs are stored in a SET:
```
Key: chat:conversation:ids
Type: SET
Value: {user123, user456, ...}
```

## Performance Characteristics

### Time Complexity
- **Save Messages**: O(n) where n is the number of messages
- **Retrieve Messages**: O(n)
- **Delete Conversation**: O(1)
- **List Conversations**: O(m) where m is the number of conversations

### Space Complexity
- Each message is serialized to JSON, typically 100-500 bytes per message
- Metadata adds minimal overhead

## Monitoring and Debugging

### Check Redis Connection

```bash
redis-cli ping
# Expected output: PONG
```

### View Stored Conversations

```bash
redis-cli
> SMEMBERS chat:conversation:ids
# Lists all conversation IDs

> LRANGE chat:conversation:user123 0 -1
# Lists all messages for a conversation
```

### Monitor Commands

```bash
# In one terminal
redis-cli monitor

# In another, make API calls
curl "http://localhost:8080?conversationId=user123&message=Hello"
```

### Check Memory Usage

```bash
redis-cli INFO memory
```

## Extending the Implementation

### Adding Support for More Message Types

To support additional message types (e.g., SYSTEM, TOOL), modify `RedisChatMemoryRepository`:

```java
private Message deserializeMessage(String json) throws IOException {
    MessageDTO dto = objectMapper.readValue(json, MessageDTO.class);
    MessageType messageType = MessageType.valueOf(dto.getType());
    
    switch(messageType) {
        case USER:
            return new UserMessage(dto.getContent());
        case ASSISTANT:
            return new AssistantMessage(dto.getContent());
        case SYSTEM:
            return new SystemMessage(dto.getContent());
        default:
            throw new IllegalArgumentException("Unsupported message type: " + messageType);
    }
}
```

### Custom Serialization

Replace the JSON serialization with a custom format:

```java
// In RedisChatMemoryRepository
private String serializeMessage(Message message) throws IOException {
    // Custom serialization logic
    return customSerializer.serialize(message);
}
```

## Troubleshooting

### "No content to map due to end-of-input" Error

This occurs when trying to deserialize an empty JSON file. Ensure:
- Redis is running and accessible
- The connection factory is properly configured
- Check Redis connectivity: `redis-cli ping`

### Connection Refused

If you get "Connection refused":
1. Check if Redis is running: `docker ps | grep redis`
2. Verify host and port in configuration
3. Check firewall rules

### Messages Not Persisting

- Verify TTL setting isn't too short: `redis-cli TTL chat:conversation:{id}`
- Check Redis memory: `redis-cli INFO memory | grep used_memory`
- Ensure Redis persistence is enabled if needed

## Security Considerations

1. **Password Protection**: Always use `spring.redis.password` in production
2. **Network Security**: Place Redis in a private network
3. **Data Sensitivity**: Message content is stored in plain text; consider encryption
4. **Access Control**: Use Redis ACLs for fine-grained access control

## Performance Tuning

### Redis Configuration

```bash
# Increase max clients
redis-cli CONFIG SET maxclients 10000

# Optimize memory
redis-cli CONFIG SET maxmemory-policy allkeys-lru

# Enable persistence
redis-cli CONFIG SET save "60 1000"
```

### Application Configuration

```properties
# Connection pool settings
spring.redis.jedis.pool.max-active=20
spring.redis.jedis.pool.max-idle=10
spring.redis.jedis.pool.min-idle=5

# Timeout settings
spring.redis.timeout=2000
```

## Testing

Example test for the Redis repository:

```java
@SpringBootTest
class RedisChatMemoryRepositoryTest {
    
    @Autowired
    private RedisChatMemoryRepository repository;
    
    @Test
    void testSaveAndRetrieveMessages() {
        String conversationId = "test-123";
        List<Message> messages = List.of(
            new UserMessage("Hello"),
            new AssistantMessage("Hi there!")
        );
        
        repository.saveAll(conversationId, messages);
        List<Message> retrieved = repository.findByConversationId(conversationId);
        
        assertEquals(2, retrieved.size());
    }
}
```

## References

- [Spring Data Redis Documentation](https://spring.io/projects/spring-data-redis)
- [Redis CLI Commands](https://redis.io/commands)
- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)

