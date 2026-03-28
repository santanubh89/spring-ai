# Spring AI Redis ChatMemoryRepository - Quick Start Guide

## Overview

This guide helps you implement and use a Redis-based `ChatMemoryRepository` for storing conversation history in your Spring AI application.

## What Was Created

### 1. **RedisChatMemoryRepository.java**
- Main implementation of `ChatMemoryRepository` using Redis
- Stores messages in JSON format
- Supports automatic TTL (Time-To-Live) for expiration
- Thread-safe operations using Redis operations

### 2. **RedisConfig.java**
- Spring configuration class for Redis
- Creates `RedisTemplate<String, String>` bean
- Creates `RedisConnectionFactory` bean
- Configurable via properties
- Only loads when `chat.memory.type=redis`

### 3. **Updated Dependencies**
- Added `spring-boot-starter-data-redis`
- Added `jedis` (Redis client)

### 4. **Updated InMemoryChatMemoryRepository.java**
- Now conditionally loaded only when Redis is NOT available
- Uses `@ConditionalOnMissingBean(RedisChatMemoryRepository.class)`

### 5. **Configuration Files**
- `application.properties` - Updated with Redis config examples
- `application-redis.properties` - Complete Redis configuration example
- `docker-compose.yml` - Easy Redis deployment

### 6. **Documentation**
- `REDIS_CHATMEMORY.md` - Comprehensive documentation

## Quick Start

### Step 1: Start Redis

**Option A: Using Docker Compose (Recommended)**
```bash
cd 11-conversational-history
docker-compose up -d
```

**Option B: Using Docker**
```bash
docker run -d --name spring-ai-redis -p 6379:6379 redis:7-alpine
```

**Option C: Using Local Redis**
```bash
redis-server
```

### Step 2: Enable Redis in Application

Edit `src/main/resources/application.properties`:

```properties
# Enable Redis-based chat memory
chat.memory.type=redis

# Redis Connection
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.database=0

# Message TTL (1 hour)
chat.memory.ttl.seconds=3600
```

### Step 3: Build and Run

```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

### Step 4: Test the API

```bash
# First message
curl "http://localhost:8080?conversationId=user123&message=What is Spring AI?"

# Follow-up message (will use context from first message)
curl "http://localhost:8080?conversationId=user123&message=Tell me more about it"

# Different user
curl "http://localhost:8080?conversationId=user456&message=Hello"
```

## Configuration Options

### Basic Configuration

```properties
# Enable Redis
chat.memory.type=redis

# Redis Server
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.database=0

# Message TTL (seconds)
chat.memory.ttl.seconds=3600
```

### With Password

```properties
spring.redis.password=your_secure_password
```

### For Cluster Mode

```properties
spring.redis.cluster.nodes=node1:6379,node2:6379,node3:6379
```

### Connection Pool

```properties
spring.redis.jedis.pool.max-active=20
spring.redis.jedis.pool.max-idle=10
spring.redis.jedis.pool.min-idle=5
```

## How It Works

### Data Flow

```
User Request
    ↓
com.spring.ai._7promptcaching.ChatController
    ↓
ChatClient with MessageChatMemoryAdvisor
    ↓
ChatMemory (from ChatMemoryConfig)
    ↓
ChatMemoryRepository (Redis Implementation)
    ↓
Redis Server
```

### Redis Data Storage

```
Key: chat:conversation:user123
Type: LIST
Content:
  [0] {"type":"USER","content":"Hello"}
  [1] {"type":"ASSISTANT","content":"Hi!"}
  [2] {"type":"USER","content":"How are you?"}
  [3] {"type":"ASSISTANT","content":"I'm great!"}
```

```
Key: chat:conversation:ids
Type: SET
Content: {user123, user456, user789}
```

## Common Operations

### Check Redis Connection

```bash
redis-cli ping
# Output: PONG
```

### View All Conversations

```bash
redis-cli
> SMEMBERS chat:conversation:ids
```

### View Messages for a Conversation

```bash
redis-cli
> LRANGE chat:conversation:user123 0 -1
# Lists all messages
```

### Delete a Conversation

```bash
redis-cli
> DEL chat:conversation:user123
> SREM chat:conversation:ids user123
```

### Monitor Redis in Real-time

```bash
redis-cli monitor
```

## Switching Between In-Memory and Redis

### Use In-Memory (Default)

Remove or comment out:
```properties
# chat.memory.type=redis
```

The system will automatically use `InMemoryChatMemoryRepository`.

### Use Redis

Set:
```properties
chat.memory.type=redis
```

The system will use `RedisChatMemoryRepository`.

## Docker Compose Details

The `docker-compose.yml` file provides:

1. **Redis Service**
   - Alpine Linux image (lightweight)
   - Persistence enabled (`--appendonly yes`)
   - LRU eviction policy
   - Health check
   - 512MB memory limit

2. **Optional: Redis Commander**
   - Web UI for Redis management
   - Uncomment in docker-compose.yml to enable
   - Access at `http://localhost:8081`

### Useful Docker Commands

```bash
# Start Redis
docker-compose up -d

# Stop Redis
docker-compose down

# View logs
docker-compose logs -f redis

# Restart Redis
docker-compose restart redis

# Remove all data
docker-compose down -v
```

## Troubleshooting

### Problem: Connection Refused

```
java.net.ConnectException: Connection refused
```

**Solution:**
1. Check Redis is running: `docker ps | grep redis`
2. Verify host/port: `redis-cli ping`
3. Check firewall: `telnet localhost 6379`

### Problem: Messages Not Saving

**Solution:**
1. Verify Redis is connected: `docker-compose logs redis`
2. Check TTL hasn't expired: `redis-cli TTL chat:conversation:user123`
3. View stored data: `redis-cli LRANGE chat:conversation:user123 0 -1`

### Problem: ClassNotFoundException

```
java.lang.ClassNotFoundException: com.spring.ai._1conversationalhistory.RedisConfig
```

**Solution:**
Rebuild the project:
```bash
./mvnw clean compile
```

### Problem: No content to map due to end-of-input

**Solution:**
This is typically from an old in-memory store. Clear and restart:
```bash
redis-cli FLUSHDB
```

## Performance Tips

1. **Adjust TTL Based on Use Case**
   ```properties
   # Short-lived (1 hour)
   chat.memory.ttl.seconds=3600
   
   # Long-lived (24 hours)
   chat.memory.ttl.seconds=86400
   
   # No expiration (-1)
   chat.memory.ttl.seconds=-1
   ```

2. **Tune Connection Pool**
   ```properties
   spring.redis.jedis.pool.max-active=20
   spring.redis.jedis.pool.min-idle=5
   ```

3. **Monitor Memory Usage**
   ```bash
   redis-cli INFO memory
   ```

4. **Set Eviction Policy**
   ```properties
   # In docker-compose.yml or redis config
   --maxmemory-policy allkeys-lru
   ```

## Security Best Practices

1. **Always Use Password in Production**
   ```properties
   spring.redis.password=${REDIS_PASSWORD}
   ```

2. **Use Private Network**
   - Don't expose Redis to the public internet
   - Use VPC/internal network

3. **Enable Persistence**
   ```bash
   redis-server --appendonly yes
   ```

4. **Regular Backups**
   ```bash
   docker-compose exec redis redis-cli BGSAVE
   ```

## Production Deployment

### Using Environment Variables

```properties
spring.redis.host=${REDIS_HOST}
spring.redis.port=${REDIS_PORT}
spring.redis.password=${REDIS_PASSWORD}
chat.memory.ttl.seconds=${CHAT_TTL}
```

### Kubernetes Example

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: app-config
data:
  SPRING_REDIS_HOST: redis-service
  SPRING_REDIS_PORT: "6379"
  CHAT_MEMORY_TYPE: redis
```

### Health Check

```bash
# In your monitoring tool
curl "http://localhost:8080/actuator/health"
```

## Support for Additional Message Types

To support more message types (SYSTEM, TOOL, etc.), extend the `deserializeMessage` method in `RedisChatMemoryRepository`:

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
        // Add more types as needed
        default:
            throw new IllegalArgumentException("Unsupported message type: " + messageType);
    }
}
```

## Testing

Create a test class:

```java
@SpringBootTest
class RedisChatMemoryRepositoryTest {
    
    @Autowired
    private RedisChatMemoryRepository repository;
    
    @Test
    void testSaveAndRetrieve() {
        String id = "test-123";
        List<Message> messages = List.of(
            new UserMessage("Hello"),
            new AssistantMessage("Hi!")
        );
        
        repository.saveAll(id, messages);
        List<Message> retrieved = repository.findByConversationId(id);
        
        assertEquals(2, retrieved.size());
    }
}
```

## Useful Links

- [Spring Data Redis](https://spring.io/projects/spring-data-redis)
- [Redis Documentation](https://redis.io/docs)
- [Spring AI Documentation](https://docs.spring.io/spring-ai/)
- [Jedis GitHub](https://github.com/redis/jedis)

## Next Steps

1. ✅ Redis setup and configuration
2. ✅ Run the application
3. ✅ Test with sample conversations
4. Consider: Add message encryption for sensitive data
5. Consider: Implement conversation analytics
6. Consider: Add Redis cluster support for high availability

