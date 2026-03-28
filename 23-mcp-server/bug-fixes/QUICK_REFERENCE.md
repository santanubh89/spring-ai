# MCP Inspector Quick Reference

## ✅ What Was Fixed

The error 32001 (Authorization Error) has been fixed by:

1. **Added CORS preflight handling** - OPTIONS requests no longer require authentication
2. **Fixed security filter chain** - Proper authorization configuration
3. **Updated port reference** - Changed from 8080 to correct 8085
4. **Enhanced API key validation** - Accepts both `myApiKey` and `mcp-ai-user.myApiKey` formats

## 🚀 Quick Start

```bash
# 1. Start the MCP Server
cd 23-mcp-server
mvn spring-boot:run

# 2. Run the Inspector (in another terminal)
npx @modelcontextprotocol/inspector

# 3. In the inspector UI, connect to:
URL: http://localhost:8085/mcp
API Key: myApiKey
```

## 📝 Inspector Connection Details

| Field | Value |
|-------|-------|
| **Protocol** | HTTP |
| **Host** | localhost |
| **Port** | 8085 |
| **Endpoint** | /mcp |
| **Full URL** | http://localhost:8085/mcp |
| **API Key Header** | X-API-Key |
| **API Key Value** | myApiKey |
| **Auth Format** | `mcp-ai-user.myApiKey` |

## 🔧 Testing the Connection

```bash
# Test with curl
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

## 🛠️ Available MCP Tools

### 1. vega-latest-videos
- **Description**: Returns Dan Vega's latest 3 videos
- **Parameters**: None
- **Returns**: Video titles and links

### 2. echo
- **Description**: Echo back a message with timestamp
- **Parameters**: `message` (required)
- **Returns**: `[TIMESTAMP] Echo: {message}`

### 3. getCurrentUser
- **Description**: Get authenticated user information
- **Parameters**: None
- **Returns**: User name, authentication status, authorities

## 🔑 Security Details

**Authentication**: API Key (header-based)
- **Header Name**: `X-API-Key`
- **ID**: `mcp-ai-user`
- **Secret**: `myApiKey`
- **Accepted Formats**:
  - Plain: `myApiKey`
  - Full: `mcp-ai-user.myApiKey`

## ⚠️ Troubleshooting Error 32001

| Issue | Solution |
|-------|----------|
| Authorization fails | Check API Key is exactly `myApiKey` |
| Connection refused | Verify server is running on port 8085 |
| CORS errors | Configuration now allows all origins |
| Server won't start | Check port 8085 isn't already in use |

## 📍 Modified Files

1. **McpSecurityConfig.java**
   - Added OPTIONS request handling
   - Fixed authorization configuration
   - Enhanced CORS setup

2. **application.properties**
   - Updated port reference from 8080 to 8085

## 🔍 Key Configuration Points

### CORS Configuration
- ✅ Allows all origins
- ✅ Allows GET, POST, OPTIONS
- ✅ Allows all headers
- ✅ No credentials required

### Authorization
- ✅ OPTIONS requests permitted (no auth needed)
- ✅ All other requests require `X-API-Key` header
- ✅ Stateless session management

### API Key Normalization
- `myApiKey` → `mcp-ai-user.myApiKey`
- `mcp-ai-user.myApiKey` → `mcp-ai-user.myApiKey` (unchanged)


