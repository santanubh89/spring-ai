# Redis ChatMemoryRepository - Command Quick Reference

## 🚀 Startup Commands

### Start Redis
```bash
# Using Docker Compose (Recommended)
docker-compose up -d

# Using Docker
docker run -d --name spring-ai-redis -p 6379:6379 redis:7-alpine

# Using Docker Compose with logs
docker-compose up

# Check status
docker ps | grep redis
```

### Start Application
```bash
# Clean build
./mvnw.cmd clean install

# Run application
./mvnw.cmd spring-boot:run

# Run with debug
./mvnw.cmd spring-boot:run --debug

# Run tests
./mvnw.cmd test

# Run specific test
./mvnw.cmd test -Dtest=RedisChatMemoryRepositoryTest
```

---

## 🧪 Testing Commands

### Maven Tests
```bash
# All tests
./mvnw.cmd test

# Only Redis tests
./mvnw.cmd test -Dtest=RedisChatMemoryRepositoryTest

# Single test method
./mvnw.cmd test -Dtest=RedisChatMemoryRepositoryTest#testSaveAndRetrieveMessages

# With debug output
./mvnw.cmd test -X

# Skipping tests during build
./mvnw.cmd clean install -DskipTests
```

### Application Tests
```bash
# Test with curl - Basic
curl "http://localhost:8080?conversationId=alice&message=Hello"

# Test with curl - Multiple messages
curl "http://localhost:8080?conversationId=alice&message=What%20is%20Spring%20AI?"
curl "http://localhost:8080?conversationId=alice&message=Tell%20me%20more%20about%20it"

# With URL encoding
curl --data-urlencode "conversationId=alice" --data-urlencode "message=Hello there!" http://localhost:8080

# Pretty print response (if using jq)
curl "http://localhost:8080?..." | jq '.'
```

---

## 🗄️ Redis CLI Commands

### Connection
```bash
# Test connection
redis-cli ping
# Expected: PONG

# Interactive mode
redis-cli

# With password
redis-cli -h localhost -p 6379 -a password

# Via Docker
docker exec spring-ai-redis redis-cli

# Via Docker with command
docker exec spring-ai-redis redis-cli ping
```

### Viewing Data
```bash
# List all conversation IDs
SMEMBERS chat:conversation:ids

# Get all messages for a conversation
LRANGE chat:conversation:alice 0 -1

# Get first 5 messages
LRANGE chat:conversation:alice 0 4

# Get last 5 messages
LRANGE chat:conversation:alice -5 -1

# Count messages in conversation
LLEN chat:conversation:alice

# Check if key exists
EXISTS chat:conversation:alice

# Get key type
TYPE chat:conversation:alice

# Get time-to-live
TTL chat:conversation:alice
```

### Server Info
```bash
# General info
INFO

# Memory info
INFO memory

# Stats
INFO stats

# Check database size
DBSIZE

# List keys
KEYS *

# List keys matching pattern
KEYS chat:*

# List keys matching conversation IDs
KEYS chat:conversation:*
```

### Data Cleanup
```bash
# Delete single conversation
DEL chat:conversation:alice

# Remove from IDs set
SREM chat:conversation:ids alice

# Delete all conversation data
DEL chat:conversation:*

# Flush entire database
FLUSHDB

# Flush all databases
FLUSHALL

# Confirm flush
DBSIZE
```

### Configuration
```bash
# Check current settings
CONFIG GET *

# Set max memory
CONFIG SET maxmemory 512mb

# Set eviction policy
CONFIG SET maxmemory-policy allkeys-lru

# Save configuration
CONFIG REWRITE

# Get specific config
CONFIG GET maxmemory
CONFIG GET maxmemory-policy
```

### Monitoring
```bash
# Real-time monitoring
MONITOR

# Slowlog
SLOWLOG GET

# Slowlog threshold
CONFIG SET slowlog-log-slower-than 10000

# Client list
CLIENT LIST

# Kill slow client
CLIENT KILL IP:PORT
```

---

## 🐳 Docker Commands

### Docker Compose
```bash
# Start Redis
docker-compose up -d

# Start with logs
docker-compose up

# Stop
docker-compose down

# Stop and remove volumes
docker-compose down -v

# Logs
docker-compose logs redis

# Follow logs
docker-compose logs -f redis

# Restart
docker-compose restart redis

# Status
docker-compose ps
```

### Docker
```bash
# Start container
docker run -d --name spring-ai-redis -p 6379:6379 redis:7-alpine

# View running containers
docker ps

# View all containers
docker ps -a

# Stop container
docker stop spring-ai-redis

# Start stopped container
docker start spring-ai-redis

# Remove container
docker rm spring-ai-redis

# View logs
docker logs spring-ai-redis

# Follow logs
docker logs -f spring-ai-redis

# Execute command in container
docker exec spring-ai-redis redis-cli ping

# Interactive shell
docker exec -it spring-ai-redis /bin/sh

# Container stats
docker stats spring-ai-redis

# Inspect container
docker inspect spring-ai-redis
```

---

## 🛠️ Debugging Commands

### Check What's Running
```bash
# View all Java processes
tasklist | findstr java (Windows)
ps aux | grep java (Mac/Linux)

# Check port availability
netstat -ano | findstr 8080 (Windows)
lsof -i :8080 (Mac/Linux)

# Check Redis port
netstat -ano | findstr 6379 (Windows)
lsof -i :6379 (Mac/Linux)
```

### Maven Diagnostics
```bash
# Clean everything
./mvnw.cmd clean

# Dependency tree
./mvnw.cmd dependency:tree

# Resolve dependencies
./mvnw.cmd dependency:resolve

# Check for updates
./mvnw.cmd versions:display-dependency-updates

# Plugin updates
./mvnw.cmd versions:display-plugin-updates
```

### Log Viewing
```bash
# Watch logs in real-time
tail -f target/logs/spring.log

# Last 100 lines
tail -100 target/logs/spring.log

# Search in logs
grep "RedisChatMemoryRepository" target/logs/spring.log

# Count occurrences
grep -c "ERROR" target/logs/spring.log

# Lines with context
grep -A 5 -B 5 "ERROR" target/logs/spring.log
```

---

## 📝 Configuration Commands

### Property File Editing
```bash
# View application.properties
cat src/main/resources/application.properties

# Edit application.properties
# Use your editor: VS Code, Notepad++, Vim, etc.

# Check specific property
grep "chat.memory.type" src/main/resources/application.properties

# Set environment variable (Windows)
set OPENAI_API_KEY=your_key

# Set environment variable (Mac/Linux)
export OPENAI_API_KEY=your_key

# Verify environment variable
echo %OPENAI_API_KEY% (Windows)
echo $OPENAI_API_KEY (Mac/Linux)
```

---

## 🎯 Common Workflows

### Complete Fresh Start
```bash
# 1. Stop everything
docker-compose down -v
./mvnw.cmd clean

# 2. Start fresh
docker-compose up -d
./mvnw.cmd clean install

# 3. Verify
docker ps | grep redis
redis-cli ping

# 4. Run
./mvnw.cmd spring-boot:run
```

### Test & Deploy
```bash
# 1. Clean build
./mvnw.cmd clean

# 2. Run tests
./mvnw.cmd test

# 3. Build jar
./mvnw.cmd package

# 4. Check jar
ls -la target/*.jar

# 5. Verify Redis running
redis-cli ping

# 6. Run jar
java -jar target/11-conversational-history-0.0.1-SNAPSHOT.jar
```

### Debug Issue
```bash
# 1. Check Redis
redis-cli ping

# 2. Check port
netstat -ano | findstr 6379

# 3. View logs
./mvnw.cmd spring-boot:run 2>&1 | tee app.log

# 4. Check Redis data
redis-cli SMEMBERS chat:conversation:ids

# 5. Monitor Redis
redis-cli MONITOR
```

### Performance Check
```bash
# 1. Check memory
redis-cli INFO memory | grep used_memory_human

# 2. Check stats
redis-cli INFO stats | grep total_commands_processed

# 3. Check connections
redis-cli CLIENT LIST | wc -l

# 4. Check key count
redis-cli DBSIZE

# 5. Run slowlog
redis-cli SLOWLOG GET 10
```

---

## 📊 Status Check Commands

### System Status
```bash
# All services running?
docker-compose ps

# Redis responding?
redis-cli ping

# Application listening?
curl http://localhost:8080

# Have data in Redis?
redis-cli DBSIZE

# User conversations exist?
redis-cli SMEMBERS chat:conversation:ids
```

### Health Check Script
```bash
#!/bin/bash
echo "1. Checking Docker..."
docker ps | grep redis

echo "2. Checking Redis..."
redis-cli ping

echo "3. Checking Application..."
curl -s http://localhost:8080 | head -c 100

echo "4. Checking Data..."
redis-cli DBSIZE

echo "5. Checking Memory..."
redis-cli INFO memory | grep used_memory_human
```

---

## 🆘 Emergency Commands

### Kill and Restart Everything
```bash
# Stop application (Ctrl+C in terminal)

# Stop Redis
docker-compose down

# Remove all data
docker-compose down -v

# Clean build
./mvnw.cmd clean

# Rebuild
./mvnw.cmd clean install

# Start Redis
docker-compose up -d

# Start application
./mvnw.cmd spring-boot:run
```

### Reset Redis Only
```bash
# Flush database
redis-cli FLUSHDB

# Confirm empty
redis-cli DBSIZE
# Should return: 0

# Application will start fresh
```

### Clear Build Cache
```bash
# Remove target directory
./mvnw.cmd clean

# Remove Maven cache (if needed)
rm -rf ~/.m2/repository/com/spring/ai

# Rebuild
./mvnw.cmd clean install
```

---

## 📋 Useful Aliases (for repeated commands)

```bash
# Add to ~/.bashrc or ~/.zshrc

# Check Redis status
alias redis-status='redis-cli ping && redis-cli DBSIZE && redis-cli INFO memory'

# View all conversations
alias redis-convs='redis-cli SMEMBERS chat:conversation:ids'

# View specific conversation
alias redis-view='redis-cli LRANGE chat:conversation:'

# Monitor Redis
alias redis-monitor='redis-cli MONITOR'

# Flush Redis
alias redis-flush='redis-cli FLUSHDB && redis-cli DBSIZE'

# Start all
alias start-redis='docker-compose up -d && sleep 2 && redis-cli ping'

# Stop all
alias stop-redis='docker-compose down'

# Rebuild app
alias rebuild='./mvnw.cmd clean install && echo "Build complete"'

# Run tests
alias test='./mvnw.cmd test'

# Run app
alias run-app='./mvnw.cmd spring-boot:run'
```

---

## 🎓 Learning Commands

### View Documentation
```bash
# List all doc files
ls -la *.md

# View quick start
cat REDIS_QUICKSTART.md | less

# View architecture
cat ARCHITECTURE_DIAGRAMS.md | less

# Search documentation
grep -r "connection refused" *.md

# View source code
cat src/main/java/com/spring/ai/_1conversationalhistory/RedisChatMemoryRepository.java | less
```

---

## 📞 Summary

### Daily Commands
```bash
# Morning: Start everything
docker-compose up -d
./mvnw.cmd spring-boot:run

# Check health
redis-cli ping
curl http://localhost:8080

# Evening: Check status
redis-cli DBSIZE
redis-cli INFO memory

# Cleanup: Stop everything
docker-compose down
```

### Weekly Commands
```bash
# Test everything
./mvnw.cmd test

# Check logs
docker-compose logs redis

# Monitor memory
redis-cli INFO memory

# Backup data (if needed)
redis-cli BGSAVE
```

### Monthly Commands
```bash
# Update dependencies
./mvnw.cmd versions:display-dependency-updates

# Full reset if needed
docker-compose down -v
./mvnw.cmd clean

# Review performance
redis-cli INFO stats
```

---

**Quick Reference Guide**
Use this to quickly find the right command for common tasks.
Refer to full documentation for detailed explanations.

Last Updated: March 20, 2026

