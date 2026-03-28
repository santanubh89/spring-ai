# Architecture Diagrams - Redis ChatMemoryRepository

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                     Spring AI Application                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  ┌───────────────────────────────────────────────────────────────┐  │
│  │                      com.spring.ai._7promptcaching.ChatController                           │  │
│  │  Handles HTTP requests for chat interactions                 │  │
│  └────────────────┬────────────────────────────────────────────┘  │
│                   │ GET /chat?conversationId=X&message=Y           │
│                   ▼                                                  │
│  ┌───────────────────────────────────────────────────────────────┐  │
│  │                    ChatClient                                 │  │
│  │  Routes requests to OpenAI API with memory advisor           │  │
│  └────────────────┬────────────────────────────────────────────┘  │
│                   │                                                  │
│                   ▼                                                  │
│  ┌───────────────────────────────────────────────────────────────┐  │
│  │          MessageChatMemoryAdvisor                             │  │
│  │  Injects conversation history into prompts                   │  │
│  └────────────────┬────────────────────────────────────────────┘  │
│                   │                                                  │
│                   ▼                                                  │
│  ┌───────────────────────────────────────────────────────────────┐  │
│  │            ChatMemory (MessageWindowChatMemory)              │  │
│  │  Manages conversation window (max 10 messages)               │  │
│  └────────────────┬────────────────────────────────────────────┘  │
│                   │                                                  │
│                   ▼                                                  │
│  ┌──────────────────────────────┬──────────────────────────────┐  │
│  │                              │                              │  │
│  ▼                              ▼                              │  │
│  ┌──────────────────────────┐   ┌──────────────────────────┐  │  │
│  │  RedisChatMemory         │   │ InMemoryChatMemory       │  │  │
│  │  Repository              │   │ Repository (fallback)    │  │  │
│  │ (@Conditional            │   │ (@ConditionalOnMissing   │  │  │
│  │  OnProperty)             │   │  Bean)                   │  │  │
│  └──────────┬───────────────┘   └──────────────────────────┘  │  │
│             │                                                   │  │
│             │ (chat.memory.type=redis)                         │  │
│             │                                                   │  │
└─────────────┼───────────────────────────────────────────────────┘  │
              │                                                        │
              ▼                                                        │
┌─────────────────────────────────────────────────────────────────────┐
│                         Redis Server                                 │
│                      (localhost:6379)                                │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  Data Structure:                                                     │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │ SET: chat:conversation:ids                                   │  │
│  │   {user123, user456, ...}                                    │  │
│  └──────────────────────────────────────────────────────────────┘  │
│                                                                      │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │ LIST: chat:conversation:user123                              │  │
│  │   [0] {"type":"USER","content":"Hello"}                      │  │
│  │   [1] {"type":"ASSISTANT","content":"Hi!"}                   │  │
│  │   [2] {"type":"USER","content":"How are you?"}               │  │
│  │   [3] {"type":"ASSISTANT","content":"I'm great!"}            │  │
│  │   ...                                                          │  │
│  └──────────────────────────────────────────────────────────────┘  │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

## Request/Response Flow

```
User Request
    │
    │ GET /chat?conversationId=alice&message=What%20is%20Spring%20AI?
    │
    ▼
┌──────────────────────────────────────────────────────────────────┐
│ com.spring.ai._7promptcaching.ChatController.chat()                                             │
│ - Extract conversationId: "alice"                                │
│ - Extract message: "What is Spring AI?"                          │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ ChatClient.prompt()                                               │
│ - Build prompt with user message                                 │
│ - Apply MessageChatMemoryAdvisor                                 │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ ChatMemory.getContext()                                          │
│ - Retrieve previous messages for conversationId="alice"          │
│ - Return last 10 messages (window size)                          │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ RedisChatMemoryRepository.findByConversationId("alice")          │
│ - Query Redis: LRANGE chat:conversation:alice 0 -1               │
│ - Return: [UserMessage(...), AssistantMessage(...), ...]         │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼ (with context)
┌──────────────────────────────────────────────────────────────────┐
│ OpenAI API Call                                                  │
│ - Send complete prompt with history and new message              │
│ - Receive response: "Spring AI is a framework..."                │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ ChatMemory.saveTurn()                                            │
│ - Add UserMessage: "What is Spring AI?"                          │
│ - Add AssistantMessage: "Spring AI is a framework..."            │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ RedisChatMemoryRepository.saveAll("alice", messages)             │
│ - Clear old messages: DEL chat:conversation:alice                │
│ - Store new messages: RPUSH chat:conversation:alice [...]        │
│ - Set TTL: EXPIRE chat:conversation:alice 3600                   │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ Redis Stores                                                     │
│ - Messages saved for future retrieval                             │
│ - Will auto-expire in 1 hour (3600 seconds)                      │
└──────────────────────┬───────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ HTTP Response                                                    │
│ Status: 200 OK                                                   │
│ Body: "Spring AI is a framework..."                              │
└──────────────────────────────────────────────────────────────────┘
                       │
                       ▼
                   Browser
```

## Component Interaction Sequence

```
Timeline: User sends message to chat

User                  com.spring.ai._7promptcaching.ChatController        ChatMemory        Redis
 │                        │                    │               │
 ├─ GET /chat ─────────►  │                    │               │
 │  conversationId="a"     │                    │               │
 │  message="Hello"        │                    │               │
 │                         │                    │               │
 │                         ├─ Build prompt ────►│               │
 │                         │                    │               │
 │                         │                    ├─ Get history ─►│
 │                         │                    │               │
 │                         │                    │ ◄─ Messages ──┤
 │                         │                    │               │
 │                         ├─ Add to prompt     │               │
 │                         ├─ Call OpenAI       │               │
 │                         ◄─ Response         │               │
 │                         │                    │               │
 │                         ├─ Save response ───►│               │
 │                         │                    ├─ Store msgs ──►│
 │                         │                    │  (SET + TTL)   │
 │                         │                    │               │
 │◄──── HTTP 200 ─────────┤                    │               │
 │ Response: "AI answer"   │                    │               │
 │                         │                    │               │
```

## Configuration Decision Tree

```
Application Start
    │
    ▼
Check application.properties
    │
    ├─ chat.memory.type = "redis"?
    │  │
    │  ├─ YES ─┬─ spring.redis.host defined?
    │  │       │
    │  │       ├─ YES ─► Load RedisConfig
    │  │       │         ├─ Create RedisConnectionFactory
    │  │       │         ├─ Create RedisTemplate
    │  │       │         └─ Create RedisChatMemoryRepository
    │  │       │
    │  │       └─ NO ──► Use defaults (localhost:6379)
    │  │
    │  └─ NO  ─┬─ RedisChatMemoryRepository bean exists?
    │          │
    │          ├─ NO  ─► Skip RedisConfig loading
    │          │         Load InMemoryChatMemoryRepository
    │          │         (fallback implementation)
    │          │
    │          └─ YES ─► Skip (bean already loaded)
    │
    ▼
ChatMemoryConfig
    │
    ├─ Create ChatMemory bean
    ├─ Use injected ChatMemoryRepository
    │  (either Redis or In-Memory)
    │
    ▼
Application Ready
    │
    ├─ com.spring.ai._7promptcaching.ChatController can now serve requests
    └─ Messages stored in Redis or memory
```

## Redis Data Model

```
┌────────────────────────────────────────────────────────┐
│            Redis Data Structures                       │
├────────────────────────────────────────────────────────┤
│                                                        │
│  SET: chat:conversation:ids                           │
│  ═══════════════════════════════════════════════════  │
│  Purpose: Track all active conversation IDs           │
│  Type: Redis SET                                      │
│  │                                                    │
│  ├─ "user123"                                         │
│  ├─ "user456"                                         │
│  ├─ "user789"                                         │
│  └─ ... (more conversation IDs)                       │
│                                                        │
├────────────────────────────────────────────────────────┤
│                                                        │
│  LIST: chat:conversation:{conversationId}             │
│  ═══════════════════════════════════════════════════  │
│  Purpose: Store messages for each conversation        │
│  Type: Redis LIST                                     │
│  TTL: Based on chat.memory.ttl.seconds (default 1hr)  │
│  │                                                    │
│  Example: chat:conversation:user123                   │
│  ├─ [0] {"type":"USER","content":"Hello"}             │
│  ├─ [1] {"type":"ASSISTANT","content":"Hi!"}          │
│  ├─ [2] {"type":"USER","content":"How are you?"}      │
│  ├─ [3] {"type":"ASSISTANT","content":"I'm great!"}   │
│  ├─ [4] {"type":"USER","content":"Tell me..."}        │
│  └─ [5] {"type":"ASSISTANT","content":"Sure..."}      │
│                                                        │
│  Operations:                                           │
│  ├─ RPUSH  : Add message to end                       │
│  ├─ LRANGE : Get message range                        │
│  ├─ LLEN   : Get message count                        │
│  ├─ EXPIRE : Set TTL for auto-cleanup                │
│  └─ DEL    : Delete conversation                      │
│                                                        │
└────────────────────────────────────────────────────────┘
```

## Class Hierarchy & Dependencies

```
┌────────────────────────────────────────────────────────┐
│         ChatMemoryRepository (Interface)               │
│  ┌──────────────────────────────────────────────────┐  │
│  │ + findConversationIds() : List<String>           │  │
│  │ + findByConversationId(id) : List<Message>       │  │
│  │ + saveAll(id, messages) : void                   │  │
│  │ + deleteByConversationId(id) : void              │  │
│  └──────────────────────────────────────────────────┘  │
└────────────────┬────────────────────────────────────────┘
                 │
                 │ implements
                 │
        ┌────────┴─────────┐
        │                  │
        ▼                  ▼
┌──────────────────┐  ┌───────────────────────┐
│   Redis Impl.    │  │  InMemory Impl.       │
│                  │  │  (Fallback)           │
│ RedisChatMemory  │  │                       │
│ Repository       │  │ InMemoryChatMemory    │
│                  │  │ Repository            │
│ ◄conditional►    │  │                       │
│ OnProperty       │  │ ◄conditional►         │
│ (redis)          │  │ OnMissingBean         │
└──────┬───────────┘  └───────────────────────┘
       │
       │ uses
       │
       ▼
┌──────────────────────────────────┐
│    RedisTemplate<String, String> │
│  (from RedisConfig bean)         │
└────────────┬─────────────────────┘
             │
             │ uses
             │
             ▼
┌──────────────────────────────────┐
│   RedisConnectionFactory         │
│  (from RedisConfig bean)         │
└────────────┬─────────────────────┘
             │
             │ connects to
             │
             ▼
┌──────────────────────────────────┐
│      Redis Server                │
│    (localhost:6379)              │
└──────────────────────────────────┘

Dependencies:
├─ ObjectMapper (Jackson)
├─ RedisTemplate (Spring Data Redis)
├─ JedisConnectionFactory (Jedis client)
└─ Spring AI ChatMemoryRepository interface
```

## Conditional Loading Flow

```
Spring Boot Application Startup
    │
    ├─ Load application.properties
    │
    ├─ Check @ConditionalOnProperty on RedisConfig
    │  │
    │  ├─ chat.memory.type = "redis" ?
    │  │  ├─ YES ─► Load RedisConfig class
    │  │  │        ├─ Create RedisConnectionFactory bean
    │  │  │        ├─ Create RedisTemplate bean
    │  │  │        └─ Create ObjectMapper bean
    │  │  │
    │  │  └─ NO ──► Skip RedisConfig class
    │  │
    │  ▼
    │
    ├─ Check @Repository on RedisChatMemoryRepository
    │  │
    │  ├─ Condition met? ──► Instantiate bean
    │  └─ Condition not met ► Skip bean instantiation
    │
    ├─ Check @Repository on InMemoryChatMemoryRepository
    │  │
    │  ├─ Check @ConditionalOnMissingBean(RedisChatMemoryRepository)
    │  │
    │  ├─ RedisChatMemoryRepository bean exists?
    │  │  ├─ YES ──► Skip InMemoryChatMemoryRepository
    │  │  └─ NO ───► Instantiate InMemoryChatMemoryRepository
    │  │
    │  ▼
    │
    ├─ Inject ChatMemoryRepository into ChatMemoryConfig
    │  (either Redis or In-Memory)
    │
    ├─ Create ChatMemory bean in ChatMemoryConfig
    │
    └─ Application Ready
```

## Performance Characteristics Diagram

```
┌──────────────────────────────────────────────────────────┐
│          Operation Performance                           │
├──────────────────────────────────────────────────────────┤
│                                                          │
│ Save Messages:                                           │
│ ├─ Clear: O(1)          ███ (nanoseconds)                │
│ ├─ Store n messages: O(n) ████████████ (milliseconds)    │
│ └─ Set TTL: O(1)        ███ (nanoseconds)                │
│                                                          │
│ Retrieve Messages:                                       │
│ ├─ LRANGE: O(n)         ████████████ (milliseconds)      │
│ └─ Deserialize: O(n)    ████████████ (milliseconds)      │
│                                                          │
│ Delete Conversation:                                     │
│ ├─ Remove ID: O(1)      ███ (nanoseconds)                │
│ └─ Delete messages: O(1)███ (nanoseconds)                │
│                                                          │
│ List Conversations:                                      │
│ └─ SMEMBERS: O(m)       ███████ (microseconds-ms)        │
│                         (m = num conversations)          │
│                                                          │
│ Network Round-trip: ~1-5ms per Redis operation           │
│                                                          │
└──────────────────────────────────────────────────────────┘
```

---

These diagrams provide a visual understanding of:
- System architecture and component interactions
- Data flow through the application
- Decision logic for configuration
- Redis data storage structure
- Class relationships and dependencies
- Performance characteristics


