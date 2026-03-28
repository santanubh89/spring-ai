# Redis ChatMemoryRepository - Complete Setup Guide

## ✅ Implementation Complete

Your Spring AI application now has a fully functional Redis-based ChatMemoryRepository with in-memory fallback support!

## 📁 Files Created/Modified

### Core Implementation Files
```
✅ src/main/java/com/spring/ai/_1conversationalhistory/
   ├── RedisChatMemoryRepository.java (NEW)
   │   └── Main Redis implementation with JSON serialization
   │
   ├── RedisConfig.java (NEW)
   │   └── Spring configuration for Redis beans
   │
   └── InMemoryChatMemoryRepository.java (UPDATED)
       └── Now conditionally loaded as fallback

✅ src/test/java/com/spring/ai/_1conversationalhistory/
   └── RedisChatMemoryRepositoryTest.java (NEW)
       └── 11 comprehensive integration tests

✅ src/main/resources/
   ├── application.properties (UPDATED)
   │   └── Added Redis configuration options
   │
   └── (no changes, keep your API key)

✅ Configuration Files
   ├── application-redis.properties (NEW)
   │   └── Complete Redis configuration template
   │
   └── docker-compose.yml (NEW)
       └── Ready-to-use Redis deployment

✅ Documentation Files
   ├── IMPLEMENTATION_SUMMARY.md (NEW)
   │   └── Overview of what was implemented
   │
   ├── REDIS_QUICKSTART.md (NEW)
   │   └── Quick start guide with examples
   │
   ├── REDIS_CHATMEMORY.md (NEW)
   │   └── Comprehensive technical documentation
   │
   ├── ARCHITECTURE_DIAGRAMS.md (NEW)
   │   └── Visual diagrams of the system
   │
   └── REDIS_SETUP_COMPLETE.md (THIS FILE)
       └── Setup verification and next steps

✅ pom.xml (UPDATED)
   └── Added Spring Data Redis + Jedis dependencies
```

## 🚀 Quick Start (5 minutes)

### Step 1: Start Redis (Choose One)

**Option A: Docker Compose (Recommended)**
```bash
cd C:\workspaces\learning\roadmap-2026\ai\spring-ai\11-conversational-history
docker-compose up -d
```

Verify Redis is running:
```bash
docker ps | grep spring-ai-redis
```

**Option B: Standalone Docker**
```bash
docker run -d --name spring-ai-redis -p 6379:6379 redis:7-alpine
```

**Option C: Docker on Windows with WSL**
```powershell
wsl docker run -d --name spring-ai-redis -p 6379:6379 redis:7-alpine
```

### Step 2: Verify Redis Connection

```bash
# Using redis-cli
redis-cli ping
# Expected output: PONG

# Or using Docker
docker exec spring-ai-redis redis-cli ping
# Expected output: PONG
```

### Step 3: Enable Redis in Your App

Edit `application.properties`:
```properties
# Enable Redis for chat memory
chat.memory.type=redis

# Redis Connection (defaults shown)
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.database=0

# Message TTL (1 hour = 3600 seconds)
chat.memory.ttl.seconds=3600
```

### Step 4: Build the Project

```bash
cd 11-conversational-history
./mvnw.cmd clean install
```

### Step 5: Run the Application

```bash
./mvnw.cmd spring-boot:run
```

Expected output:
```
...
2026-03-20T... INFO ... com.spring.ai._1conversationalhistory.Application : Starting Application...
2026-03-20T... INFO ... com.spring.ai._1conversationalhistory.RedisConfig : Redis configuration loaded
2026-03-20T... INFO ... RedisChatMemoryRepository initialized with TTL: 3600 seconds
2026-03-20T... INFO ... o.s.boot.web.embedded.tomcat.TomcatWebServer : Tomcat started on port 8080
```

### Step 6: Test the API

```bash
# First message (new conversation)
curl "http://localhost:8080?conversationId=alice&message=Hello%20there!"

# Follow-up message (uses context)
curl "http://localhost:8080?conversationId=alice&message=How%20are%20you?"

# Different user (separate conversation)
curl "http://localhost:8080?conversationId=bob&message=Hi%20Bob!"
```

## 🔍 Verification Checklist

### ✓ Configuration
- [ ] `chat.memory.type=redis` is set in `application.properties`
- [ ] `spring.redis.host` and `spring.redis.port` are correct
- [ ] Redis is running and accessible

### ✓ Dependencies
- [ ] `spring-boot-starter-data-redis` is in `pom.xml`
- [ ] `jedis` is in `pom.xml`
- [ ] Both dependencies are downloaded: `mvn dependency:resolve`

### ✓ Code
- [ ] `RedisChatMemoryRepository.java` exists and compiles
- [ ] `RedisConfig.java` exists and compiles
- [ ] `InMemoryChatMemoryRepository.java` has `@ConditionalOnMissingBean` annotation

### ✓ Runtime
- [ ] Application starts without errors
- [ ] Logs show "Redis configuration loaded"
- [ ] API responds to requests
- [ ] Redis stores messages: `redis-cli LRANGE chat:conversation:alice 0 -1`

## 📊 How It Works

### Data Flow
```
User Request
    ↓
com.spring.ai._7promptcaching.ChatController
    ↓
ChatClient + MessageChatMemoryAdvisor
    ↓
ChatMemory (Window of 10 messages)
    ↓
RedisChatMemoryRepository
    ↓
Redis Server (localhost:6379)
    ↓
OpenAI API
    ↓
Response
```

### Redis Data Storage
```
SET: chat:conversation:ids
  {alice, bob, carol, ...}

LIST: chat:conversation:alice
  [0] {"type":"USER","content":"Hello there!"}
  [1] {"type":"ASSISTANT","content":"Hi Alice!..."}
  [2] {"type":"USER","content":"How are you?"}
  [3] {"type":"ASSISTANT","content":"I'm doing well!..."}
  ...
```

## 🔧 Configuration Options

### Minimal (Uses Defaults)
```properties
chat.memory.type=redis
```

### Production
```properties
chat.memory.type=redis
spring.redis.host=${REDIS_HOST}
spring.redis.port=${REDIS_PORT}
spring.redis.password=${REDIS_PASSWORD}
spring.redis.database=0
chat.memory.ttl.seconds=86400
spring.redis.jedis.pool.max-active=30
```

### With Password
```properties
spring.redis.password=your_secure_password_here
```

### Cluster Mode
```properties
spring.redis.cluster.nodes=node1:6379,node2:6379,node3:6379
```

## 📖 Available Documentation

| Document | Purpose | Read When |
|----------|---------|-----------|
| **IMPLEMENTATION_SUMMARY.md** | Overview of implementation | First overview |
| **REDIS_QUICKSTART.md** | Step-by-step guide | Getting started |
| **REDIS_CHATMEMORY.md** | Technical deep-dive | Need details |
| **ARCHITECTURE_DIAGRAMS.md** | Visual explanations | Learning system |
| **RedisChatMemoryRepositoryTest.java** | Test examples | Writing tests |

## 🧪 Running Tests

### Run All Tests
```bash
./mvnw.cmd test
```

### Run Redis Tests Only
```bash
./mvnw.cmd test -Dtest=RedisChatMemoryRepositoryTest
```

### Test Coverage
```
✓ Save and retrieve messages
✓ Multiple conversations
✓ Message type preservation
✓ Special characters handling
✓ Delete conversations
✓ Large conversations (100+ messages)
✓ Empty conversations
✓ TTL functionality
✓ Error handling
```

## 🐛 Troubleshooting

### "Connection refused" Error
```
Solution:
1. Check Redis is running: docker ps | grep redis
2. Verify host/port: redis-cli -h localhost -p 6379 ping
3. Check firewall: telnet localhost 6379
```

### "No content to map due to end-of-input" Error
```
Solution:
1. This happens with corrupt cache files
2. Flush Redis: redis-cli FLUSHDB
3. Restart application
```

### Messages Not Saving
```
Solution:
1. Verify connection: redis-cli PING
2. Check logs: Look for "RedisChatMemoryRepository" in logs
3. Verify TTL: redis-cli TTL chat:conversation:alice
4. Check Redis memory: redis-cli INFO memory
```

### Application Won't Start
```
Solution:
1. Ensure Redis is running first
2. Check chat.memory.type=redis is set
3. Verify no port conflicts (8080, 6379)
4. Check logs for specific error message
```

## 🎯 Common Operations

### View All Conversations
```bash
redis-cli
> SMEMBERS chat:conversation:ids
```

### View Messages for a Conversation
```bash
redis-cli
> LRANGE chat:conversation:alice 0 -1
```

### Delete a Conversation
```bash
redis-cli
> DEL chat:conversation:alice
> SREM chat:conversation:ids alice
```

### Monitor Redis in Real-time
```bash
redis-cli MONITOR
# (Then make API calls in another terminal)
```

### Check Redis Memory Usage
```bash
redis-cli INFO memory | grep used_memory_human
```

## 📈 Performance Tips

1. **Adjust Message Window Size**
   ```java
   // In ChatMemoryConfig.java
   .maxMessages(20)  // Default is 10
   ```

2. **Optimize TTL**
   ```properties
   # Short-lived (1 hour)
   chat.memory.ttl.seconds=3600
   
   # Long-lived (24 hours)
   chat.memory.ttl.seconds=86400
   
   # No expiration
   chat.memory.ttl.seconds=-1
   ```

3. **Connection Pool**
   ```properties
   spring.redis.jedis.pool.max-active=20
   spring.redis.jedis.pool.min-idle=5
   ```

## 🔐 Security Best Practices

### Development
```properties
spring.redis.host=localhost
spring.redis.port=6379
# No password needed locally
```

### Production
```properties
spring.redis.host=${REDIS_HOST}
spring.redis.port=${REDIS_PORT}
spring.redis.password=${REDIS_PASSWORD}
chat.memory.type=redis
```

### Environment Variables (Recommended)
```bash
export REDIS_HOST=redis.prod.example.com
export REDIS_PORT=6379
export REDIS_PASSWORD=secure_password
```

Then in `application.properties`:
```properties
spring.redis.host=${REDIS_HOST}
spring.redis.port=${REDIS_PORT}
spring.redis.password=${REDIS_PASSWORD}
```

## 🆘 Getting Help

1. **Check Documentation**
   - Read REDIS_QUICKSTART.md for step-by-step guide
   - Read REDIS_CHATMEMORY.md for technical details
   - Check ARCHITECTURE_DIAGRAMS.md for visual explanations

2. **Review Test Cases**
   - Open RedisChatMemoryRepositoryTest.java
   - See how each operation should work

3. **Check Redis Connection**
   ```bash
   redis-cli ping
   redis-cli SMEMBERS chat:conversation:ids
   ```

4. **Review Logs**
   - Look for "RedisChatMemoryRepository" log lines
   - Check "RedisConfig" for configuration issues
   - Search for "ERROR" for any problems

## 🎉 Success Criteria

You have successfully completed the setup when:

✅ Redis container is running
```bash
docker ps | grep redis
# Shows: spring-ai-redis up
```

✅ Application starts without errors
```bash
./mvnw.cmd spring-boot:run
# Shows: Tomcat started on port 8080
```

✅ API responds with context awareness
```bash
# First: "Hello"
curl "http://localhost:8080?conversationId=alice&message=Hello"

# Second: "Tell me about Spring AI"
curl "http://localhost:8080?conversationId=alice&message=Tell%20me%20about%20Spring%20AI"
# Response should refer back to the first message
```

✅ Messages are stored in Redis
```bash
redis-cli
> LRANGE chat:conversation:alice 0 -1
# Shows: Two JSON messages
```

✅ Tests pass
```bash
./mvnw.cmd test
# All tests pass
```

## 📝 Next Steps

1. **Immediate**
   - [ ] Start Redis: `docker-compose up -d`
   - [ ] Enable Redis: Set `chat.memory.type=redis`
   - [ ] Build project: `./mvnw.cmd clean install`
   - [ ] Run application: `./mvnw.cmd spring-boot:run`
   - [ ] Test API: Make sample requests

2. **Short-term**
   - [ ] Run test suite: `./mvnw.cmd test`
   - [ ] Monitor messages: `redis-cli MONITOR`
   - [ ] Check performance: `redis-cli INFO stats`
   - [ ] Review logs: Search for "RedisChatMemoryRepository"

3. **Medium-term**
   - [ ] Configure for your environment
   - [ ] Add message encryption (optional)
   - [ ] Set up monitoring/alerting
   - [ ] Deploy to staging environment

4. **Long-term**
   - [ ] Deploy to production
   - [ ] Set up Redis cluster for HA
   - [ ] Implement analytics on conversations
   - [ ] Add message backup strategy

## 🎓 Learning Resources

- [Spring Data Redis Documentation](https://spring.io/projects/spring-data-redis)
- [Redis Documentation](https://redis.io/docs)
- [Spring AI Documentation](https://docs.spring.io/spring-ai/)
- [Docker Redis Image](https://hub.docker.com/_/redis)
- [Jedis GitHub Repository](https://github.com/redis/jedis)

## 📞 Support

If you encounter issues:

1. **Check the logs** - Most issues are visible in application logs
2. **Read REDIS_QUICKSTART.md** - Has common solutions
3. **Review test cases** - Show how things should work
4. **Verify prerequisites** - Redis must be running
5. **Inspect Redis directly** - Use `redis-cli` to debug

## ✨ Summary

You now have:

✅ **RedisChatMemoryRepository** - Main Redis implementation
✅ **RedisConfig** - Spring configuration
✅ **In-Memory Fallback** - Works without Redis
✅ **Docker Compose** - Easy Redis setup
✅ **Comprehensive Tests** - 11 test cases
✅ **Complete Documentation** - 5 guide documents
✅ **Configuration Examples** - Multiple scenarios

**Everything is ready to use!**

Start Redis, enable the configuration, and your Spring AI chat app will now store conversation history persistently across instances.

---

**Status**: ✅ **COMPLETE AND READY FOR USE**

**Last Updated**: March 20, 2026
**Implementation Version**: 1.0
**Redis Version**: 7.0+
**Spring Boot Version**: 4.0.4
**Spring AI Version**: 2.0.0-M3

