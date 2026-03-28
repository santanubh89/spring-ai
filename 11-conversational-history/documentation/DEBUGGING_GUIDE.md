# Debugging Guide - Redis ChatMemoryRepository

## Quick Diagnosis Flowchart

```
Problem: Application won't start?
    │
    ├─► Check: Is Redis running?
    │   ├─ YES ────► Continue to next check
    │   └─ NO  ────► START REDIS
    │              docker-compose up -d
    │              or
    │              docker run -d --name redis -p 6379:6379 redis:7-alpine
    │
    ├─► Check: Is chat.memory.type=redis set?
    │   ├─ YES ────► Continue to next check
    │   └─ NO  ────► SET IN application.properties
    │              chat.memory.type=redis
    │              (or comment it out for in-memory fallback)
    │
    ├─► Check: Can you connect to Redis?
    │   ├─ YES ────► Continue to next check
    │   └─ NO  ────► Run: redis-cli ping
    │              If error, check:
    │              - Redis is running: docker ps
    │              - Port 6379 is open: telnet localhost 6379
    │              - Firewall rules
    │
    ├─► Check: Does application.properties have OPENAI_API_KEY?
    │   ├─ YES ────► Continue to next check
    │   └─ NO  ────► Set: spring.ai.openai.api-key=${OPENAI_API_KEY}
    │              and export OPENAI_API_KEY=your_key
    │
    ├─► Check: Are dependencies installed?
    │   ├─ YES ────► Try running application
    │   └─ NO  ────► Run: ./mvnw.cmd clean install
    │
    └─► Application should start now!
        Listen for log message:
        "RedisChatMemoryRepository initialized with TTL..."
```

## Problem: Messages Not Being Saved

```
Symptom: Each request starts a new conversation

Debug Steps:

1. Check Redis Connection
   ┌─────────────────────────────────────┐
   │ redis-cli ping                      │
   │ # Should return: PONG                │
   │                                     │
   │ If fails: Check redis is running    │
   │ docker ps | grep redis              │
   └─────────────────────────────────────┘

2. Check Messages Are Stored
   ┌─────────────────────────────────────┐
   │ redis-cli                           │
   │ > SMEMBERS chat:conversation:ids    │
   │ # Should return conversation IDs    │
   │                                     │
   │ > LRANGE chat:conversation:alice 0 -1
   │ # Should return saved messages      │
   └─────────────────────────────────────┘

3. Check TTL Has Not Expired
   ┌─────────────────────────────────────┐
   │ redis-cli                           │
   │ > TTL chat:conversation:alice       │
   │ # Should return seconds remaining   │
   │ # If -2: key doesn't exist          │
   │ # If -1: no expiration set          │
   └─────────────────────────────────────┘

4. Check Application Logs
   ┌─────────────────────────────────────┐
   │ Look for lines containing:          │
   │ - "RedisChatMemoryRepository"       │
   │ - "saveAll"                         │
   │ - "ERROR" or "WARN"                 │
   │                                     │
   │ In application output or logs       │
   └─────────────────────────────────────┘

5. Check Configuration
   ┌─────────────────────────────────────┐
   │ In application.properties verify:   │
   │ chat.memory.type=redis              │
   │ spring.redis.host=localhost         │
   │ spring.redis.port=6379              │
   │ spring.ai.openai.api-key=...        │
   └─────────────────────────────────────┘
```

## Problem: "Connection Refused"

```
Error Message:
java.net.ConnectException: Connection refused to host: localhost

Root Cause Analysis:

1. Is Redis running?
   ┌──────────────────────────────────────┐
   │ docker ps                            │
   │ # Should show spring-ai-redis        │
   │                                      │
   │ If not:                              │
   │ docker-compose up -d                 │
   └──────────────────────────────────────┘

2. Is Redis listening on the right port?
   ┌──────────────────────────────────────┐
   │ docker logs spring-ai-redis          │
   │ # Should show "Ready to accept conn" │
   │                                      │
   │ Or: redis-cli -h localhost -p 6379   │
   │ > ping                               │
   │ # Should return PONG                 │
   └──────────────────────────────────────┘

3. Is there a port conflict?
   ┌──────────────────────────────────────┐
   │ netstat -ano | findstr 6379 (Windows)│
   │ # Should show only Redis process     │
   │                                      │
   │ If port is in use by another app:   │
   │ - Change redis port in docker-compose│
   │ - Change spring.redis.port property  │
   └──────────────────────────────────────┘

4. Is the application using the right host/port?
   ┌──────────────────────────────────────┐
   │ In application.properties:           │
   │ spring.redis.host=localhost          │
   │ spring.redis.port=6379               │
   │                                      │
   │ Must match Docker port mapping       │
   │ ports: "6379:6379" in docker-compose │
   └──────────────────────────────────────┘
```

## Problem: "No content to map due to end-of-input"

```
Error Message:
com.fasterxml.jackson.databind.exc.MismatchedInputException: 
No content to map due to end-of-input

Root Cause: Corrupted or empty cache file

Solution Steps:

1. Flush Redis Database
   ┌────────────────────────────────────┐
   │ redis-cli FLUSHDB                  │
   │ # Clears all Redis data            │
   │                                    │
   │ Verify:                            │
   │ redis-cli DBSIZE                   │
   │ # Should return: 0                 │
   └────────────────────────────────────┘

2. Restart Application
   ┌────────────────────────────────────┐
   │ 1. Stop current application        │
   │ 2. Run: ./mvnw.cmd clean           │
   │ 3. Run: ./mvnw.cmd spring-boot:run │
   └────────────────────────────────────┘

3. Test with Fresh Data
   ┌────────────────────────────────────┐
   │ curl "http://localhost:8080?conver│
   │ sationId=test&message=Hello"       │
   │                                    │
   │ Should return AI response          │
   └────────────────────────────────────┘
```

## Problem: Memory Keeps Growing

```
Symptom: Redis memory usage increases constantly

Root Cause Analysis:

1. Check TTL Settings
   ┌────────────────────────────────────┐
   │ Current setting in application.props:
   │ chat.memory.ttl.seconds=3600       │
   │                                    │
   │ If -1 set, no messages ever expire │
   │                                    │
   │ Verify in Redis:                   │
   │ redis-cli                          │
   │ > TTL chat:conversation:alice      │
   │ # Should show seconds (not -1)     │
   └────────────────────────────────────┘

2. Check Redis Memory Policy
   ┌────────────────────────────────────┐
   │ redis-cli INFO memory              │
   │ # Check used_memory vs maxmemory   │
   │                                    │
   │ docker-compose.yml should have:    │
   │ --maxmemory 512mb                  │
   │ --maxmemory-policy allkeys-lru     │
   └────────────────────────────────────┘

3. Set Eviction Policy
   ┌────────────────────────────────────┐
   │ redis-cli                          │
   │ > CONFIG SET maxmemory-policy \    │
   │   allkeys-lru                      │
   │                                    │
   │ Or in docker-compose.yml:          │
   │ --maxmemory-policy allkeys-lru     │
   └────────────────────────────────────┘

4. Monitor Memory Usage
   ┌────────────────────────────────────┐
   │ Watch memory in real-time:         │
   │ redis-cli                          │
   │ > MONITOR                          │
   │                                    │
   │ Or check periodically:             │
   │ redis-cli INFO memory | grep \     │
   │ used_memory_human                  │
   └────────────────────────────────────┘
```

## Problem: Tests Fail

```
Error: RedisChatMemoryRepositoryTest failures

Debugging:

1. Is Redis Running?
   ┌────────────────────────────────────┐
   │ docker ps | grep redis             │
   │ # If not running, start:           │
   │ docker-compose up -d               │
   └────────────────────────────────────┘

2. Run Tests with Debug
   ┌────────────────────────────────────┐
   │ ./mvnw.cmd test -Dtest=Redis...    │
   │ Test -X -e                         │
   │ # -X: Debug mode                   │
   │ # -e: Show errors                  │
   └────────────────────────────────────┘

3. Check Test Logs
   ┌────────────────────────────────────┐
   │ Look for:                          │
   │ - Connection errors                │
   │ - Assertion failures               │
   │ - Setup issues                     │
   │                                    │
   │ Fix issues and re-run              │
   └────────────────────────────────────┘

4. Run Single Test Method
   ┌────────────────────────────────────┐
   │ ./mvnw.cmd test \                  │
   │ -Dtest=RedisChatMemoryRepository   │
   │ Test#testSaveAndRetrieveMessages   │
   └────────────────────────────────────┘
```

## Problem: Slow Performance

```
Symptom: Each request takes more than 1 second

Root Cause Analysis:

1. Check Network Latency
   ┌────────────────────────────────────┐
   │ time redis-cli ping                │
   │ # Should be < 5ms                  │
   │                                    │
   │ If > 50ms, network issue           │
   └────────────────────────────────────┘

2. Check Redis Server Load
   ┌────────────────────────────────────┐
   │ redis-cli INFO stats               │
   │ # Check:                           │
   │ total_commands_processed           │
   │ instantaneous_ops_per_sec          │
   │                                    │
   │ redis-cli INFO server              │
   │ # Check CPU usage                  │
   └────────────────────────────────────┘

3. Check Connection Pool
   ┌────────────────────────────────────┐
   │ In application.properties:         │
   │ spring.redis.jedis.pool.max-active │
   │ spring.redis.jedis.pool.min-idle   │
   │                                    │
   │ Increase if pool is exhausted      │
   └────────────────────────────────────┘

4. Profile the Application
   ┌────────────────────────────────────┐
   │ Enable debug logging:              │
   │ logging.level.com.spring.ai=DEBUG  │
   │                                    │
   │ Look for slow operations           │
   │ in the logs                        │
   └────────────────────────────────────┘
```

## Problem: Application Uses In-Memory Instead of Redis

```
Symptom: Conversations lost when restarting app

Root Cause: InMemoryChatMemoryRepository is loaded instead of Redis

Verify:

1. Check What's Loaded
   ┌────────────────────────────────────┐
   │ Look for log line:                 │
   │ "RedisChatMemoryRepository         │
   │  initialized with TTL..."          │
   │                                    │
   │ If NOT present, it's using         │
   │ InMemoryChatMemoryRepository       │
   └────────────────────────────────────┘

2. Verify Configuration
   ┌────────────────────────────────────┐
   │ In application.properties:         │
   │ chat.memory.type=redis             │
   │                                    │
   │ Is this line present and enabled?  │
   │ Check no # at the beginning        │
   └────────────────────────────────────┘

3. Check Redis is Running
   ┌────────────────────────────────────┐
   │ redis-cli ping                     │
   │ # Must return PONG                 │
   │                                    │
   │ If fails, start Redis:             │
   │ docker-compose up -d               │
   └────────────────────────────────────┘

4. Check Bean Initialization
   ┌────────────────────────────────────┐
   │ Restart with verbose logging:      │
   │ logging.level.org.springframework. │
   │ boot.autoconfigure=DEBUG           │
   │                                    │
   │ Look for:                          │
   │ "Condition @ConditionalOnProperty" │
   │ "matched: true" or "matched: false"│
   └────────────────────────────────────┘

5. Force Redis by Removing In-Memory
   ┌────────────────────────────────────┐
   │ If you want ONLY Redis:            │
   │ Delete file:                       │
   │ InMemoryChatMemoryRepository.java  │
   │ (Not recommended, but works)       │
   └────────────────────────────────────┘
```

## Problem: "Unsatisfied Dependency" Error

```
Error Message:
org.springframework.beans.factory.UnsatisfiedDependencyException:
Error creating bean... no qualifying bean of type 
ChatMemoryRepository found

Root Cause: Neither Redis nor In-Memory repository loaded

Solution:

1. Check Both Implementations
   ┌────────────────────────────────────┐
   │ Verify these files exist:          │
   │ - RedisChatMemoryRepository.java   │
   │ - InMemoryChatMemoryRepository.java│
   │                                    │
   │ If missing, recreate them          │
   └────────────────────────────────────┘

2. Check Bean Annotations
   ┌────────────────────────────────────┐
   │ RedisChatMemoryRepository should   │
   │ have: @Repository                  │
   │                                    │
   │ InMemoryChatMemoryRepository should│
   │ have: @Repository                  │
   │ @ConditionalOnMissingBean(...)     │
   └────────────────────────────────────┘

3. Rebuild Project
   ┌────────────────────────────────────┐
   │ ./mvnw.cmd clean compile           │
   │                                    │
   │ Check for compilation errors       │
   └────────────────────────────────────┘
```

## Diagnostic Commands Cheat Sheet

```
Redis Status:
├─ redis-cli ping
├─ redis-cli INFO server
├─ redis-cli INFO memory
├─ docker ps | grep redis
├─ docker logs spring-ai-redis
└─ docker stats spring-ai-redis

Conversation Data:
├─ redis-cli SMEMBERS chat:conversation:ids
├─ redis-cli LRANGE chat:conversation:alice 0 -1
├─ redis-cli LLEN chat:conversation:alice
├─ redis-cli TTL chat:conversation:alice
└─ redis-cli HGETALL chat:conversation:alice

Application:
├─ tail -f application.log | grep RedisChatMemoryRepository
├─ ./mvnw.cmd clean compile
├─ ./mvnw.cmd test
├─ ./mvnw.cmd dependency:tree
└─ curl "http://localhost:8080?conversationId=test&message=hello"

Cleanup:
├─ redis-cli FLUSHDB
├─ redis-cli FLUSHALL
├─ docker-compose down
├─ docker-compose down -v
└─ ./mvnw.cmd clean
```

## When All Else Fails

1. **Complete Reset**
   ```bash
   # Stop everything
   docker-compose down -v
   ./mvnw.cmd clean
   
   # Start fresh
   docker-compose up -d
   ./mvnw.cmd clean install
   ./mvnw.cmd spring-boot:run
   ```

2. **Check System Resources**
   ```bash
   # Ensure enough resources
   docker stats
   # Should show CPU and Memory available
   ```

3. **Review Application Logs**
   ```bash
   # Save logs to file
   ./mvnw.cmd spring-boot:run > app.log 2>&1
   # Then analyze app.log
   ```

4. **Check Spring AI Compatibility**
   ```bash
   # In pom.xml, verify versions
   Spring Boot: 4.0.4
   Spring AI: 2.0.0-M3
   ```

5. **Verify OpenAI API**
   ```bash
   # Test API key works
   curl https://api.openai.com/v1/models \
     -H "Authorization: Bearer $OPENAI_API_KEY" | head -20
   ```

---

**Need More Help?**
- Read: REDIS_QUICKSTART.md
- Read: REDIS_CHATMEMORY.md
- Check: RedisChatMemoryRepositoryTest.java for examples
- Review: Application logs and Redis logs

