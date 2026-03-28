# Changes Made to Fix Error 32001

## Summary
Fixed MCP Inspector connection error 32001 (Authorization Failure) by correcting security configuration and CORS handling.

---

## File 1: McpSecurityConfig.java

### Change 1: Added OPTIONS Request Handling
**Before:**
```java
.authorizeHttpRequests(authz -> authz.anyRequest().authenticated())
```

**After:**
```java
.authorizeHttpRequests(authz -> authz
        .requestMatchers(HttpMethod.OPTIONS).permitAll()  // Allow CORS preflight
        .anyRequest().authenticated())
```

**Why**: CORS preflight requests (OPTIONS) were being blocked, causing the inspector to fail. Now they're allowed without authentication.

---

### Change 2: Improved Error Handling in API Key Converter
**Before:**
```java
catch (IllegalArgumentException ex) {
    throw new BadCredentialsException(ex.getMessage(), ex);
}
```

**After:**
```java
catch (IllegalArgumentException ex) {
    throw new BadCredentialsException("Invalid API Key format: " + ex.getMessage(), ex);
}
```

**Why**: Better error messages for debugging when API key format is invalid.

---

### Change 3: Improved Comment Clarity
**Before:**
```java
// Inspector can send either `X-API-Key: myApiKey` or `X-API-Key: mcp-ai-srv.myApiKey`.
private ApiKeyEntityRepository<?> apiKeyRepository() {
    var apiKey = ApiKeyEntityImpl.builder()
            .name("Test API Key").id(API_KEY_ID).secret("myApiKey").build();
```

**After:**
```java
// Inspector can send either `X-API-Key: myApiKey` or `X-API-Key: mcp-ai-user.myApiKey`.
// Both formats will be accepted and matched against the repository
private ApiKeyEntityRepository<?> apiKeyRepository() {
    var apiKey = ApiKeyEntityImpl.builder()
            .name("Test API Key")
            .id(API_KEY_ID)
            .secret("myApiKey")
            .build();
```

**Why**: 
- Correct the typo (mcp-ai-srv → mcp-ai-user)
- Better code formatting for readability
- Clearer documentation

---

## File 2: application.properties

### Change: Updated Port Reference
**Before:**
```properties
#npx @modelcontextprotocol/inspector
#http://localhost:8080/mcp
```

**After:**
```properties
#npx @modelcontextprotocol/inspector
#http://localhost:8085/mcp
```

**Why**: Port 8080 is the default but the application is configured to run on 8085. This ensures documentation matches reality.

---

## Root Cause of Error 32001

### Problem
The MCP Inspector was making CORS preflight requests (HTTP OPTIONS) before sending the actual MCP protocol requests. These preflight requests were being rejected with 401 Unauthorized, causing error 32001.

### Flow Before Fix
```
Inspector Browser
    ↓
OPTIONS request (CORS preflight)
    ↓
Security Filter
    ↓
❌ Requires X-API-Key header (but OPTIONS requests don't have it)
    ↓
401 Unauthorized
    ↓
Error 32001 - Authorization Failed
```

### Flow After Fix
```
Inspector Browser
    ↓
OPTIONS request (CORS preflight)
    ↓
Security Filter
    ↓
✅ OPTIONS requests are explicitly permitted
    ↓
200 OK (CORS preflight succeeds)
    ↓
POST request with X-API-Key header
    ↓
✅ API Key validated
    ↓
MCP Protocol Handler
    ↓
✅ Connection Established
```

---

## API Key Authentication Flow

### How It Works Now

1. **Inspector sends API Key**
   ```
   Header: X-API-Key: myApiKey
   ```

2. **Security Converter processes it**
   ```java
   String normalizedValue = "myApiKey".contains(".") 
       ? "myApiKey" 
       : "mcp-ai-user" + "." + "myApiKey";
   // Result: mcp-ai-user.myApiKey
   ```

3. **API Key is validated**
   ```java
   ApiKeyImpl.from("mcp-ai-user.myApiKey")
   // Extracts id="mcp-ai-user", secret="myApiKey"
   ```

4. **Matched against repository**
   ```java
   // Repository contains:
   // id="mcp-ai-user", secret="myApiKey" ✅ MATCH
   ```

5. **Authentication succeeds**
   ```
   ✅ Authenticated request proceeds to MCP handler
   ```

---

## Testing the Fix

### 1. Basic Connection Test
```bash
# Should return 200 with CORS headers
curl -i -X OPTIONS http://localhost:8085/mcp \
  -H "Origin: http://localhost:3000" \
  -H "Access-Control-Request-Method: POST"
```

### 2. API Key Authentication Test
```bash
# Should successfully authenticate
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

### 3. Inspector Connection
```bash
# Start inspector and connect to http://localhost:8085/mcp
# With API Key: myApiKey
npx @modelcontextprotocol/inspector
```

---

## Configuration Summary

| Component | Configuration |
|-----------|---|
| **Port** | 8085 |
| **Protocol** | HTTP (Streamable) |
| **CORS** | Allowed (all origins, GET/POST/OPTIONS) |
| **Authentication** | API Key (X-API-Key header) |
| **API Key ID** | mcp-ai-user |
| **API Key Secret** | myApiKey |
| **Session** | STATELESS |
| **CSRF** | Disabled (for JSON-RPC) |

---

## Security Considerations

### Current Setup (Development)
✅ Good for local testing and development
- CORS allows all origins
- API key stored in memory
- No HTTPS

### Recommended for Production
- Restrict CORS to specific domains
- Store API keys in secure database/vault
- Use HTTPS/TLS
- Implement key rotation
- Add rate limiting
- Add audit logging


