# MCP Server Inspector Setup Guide

## Problem Fixed: Error 32001

Error 32001 from the MCP inspector indicates an **Authorization/Authentication Failure**. This has been fixed in your configuration.

## What Was Wrong

1. **Missing OPTIONS handling**: CORS preflight requests weren't being allowed
2. **Security filter order**: The authorization wasn't correctly configured
3. **Port mismatch**: The comment referenced port 8080 instead of 8085

## What Was Fixed

### 1. Security Filter Chain Configuration
- Added explicit handling for HTTP OPTIONS requests (CORS preflight)
- Ensured all other requests require authentication
- Properly configured session management (STATELESS)

### 2. API Key Authentication
- The converter accepts both formats:
  - `X-API-Key: myApiKey` (plain secret)
  - `X-API-Key: mcp-ai-user.myApiKey` (id.secret format)
- Automatically normalizes plain secrets by prepending `mcp-ai-user.`

### 3. CORS Configuration
- Allows all origins (`*`)
- Allows GET, POST, and OPTIONS methods
- Allows all headers
- Does not require credentials

## How to Use the Inspector

### 1. Start the MCP Server
```bash
cd C:\workspaces\learning\roadmap-2026\ai\spring-ai\23-mcp-server
mvn spring-boot:run
```

The server will start on `http://localhost:8085`

### 2. Install and Run the MCP Inspector
```bash
npx @modelcontextprotocol/inspector
```

### 3. Connect in the Inspector UI
When the inspector opens, connect to your MCP server with:

**URL**: `http://localhost:8085/mcp`
**API Key**: `myApiKey`

### 4. Alternative Connection Methods

#### Using Full API Key Format
If the plain format doesn't work, try the full format:
```
X-API-Key: mcp-ai-user.myApiKey
```

#### Using JavaScript/Node.js Client
```javascript
const client = new McpClient({
  url: 'http://localhost:8085/mcp',
  apiKey: 'myApiKey'
});
```

#### Using cURL (for testing)
```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

## Available Tools

Your MCP server exposes the following tools:

### 1. `vega-latest-videos`
Returns Dan Vega's latest 3 videos with descriptions and links.

**Usage**: No parameters required

### 2. `echo`
Echo back a message with a timestamp.

**Parameters**:
- `message` (required): Message to echo

**Example**: `echo("Hello MCP")`

### 3. `getCurrentUser`
Get information about the currently authenticated user.

**Returns**:
- `name`: The authenticated user name
- `authenticated`: Authentication status
- `authorities`: List of granted authorities

## API Key Configuration

**Location**: `McpSecurityConfig.java` → `apiKeyRepository()` method

**Current Credentials**:
- **ID**: `mcp-ai-user`
- **Secret**: `myApiKey`

To change the API key, modify the `apiKeyRepository()` method:
```java
var apiKey = ApiKeyEntityImpl.builder()
    .name("Test API Key")
    .id("your-id")  // Change this
    .secret("your-secret")  // Change this
    .build();
```

## Troubleshooting

### Error 32001 Still Appears
1. Ensure the server is running on port 8085
2. Check that the `X-API-Key` header is being sent
3. Verify the API key matches: `myApiKey`
4. Check server logs for detailed error messages

### CORS Errors
- The configuration now allows all origins and methods
- Ensure you're using `http://` not `https://`

### Connection Refused
1. Verify the server is running: `http://localhost:8085`
2. Check Windows Firewall isn't blocking port 8085
3. Review Spring Boot startup logs for errors

## Security Notes

⚠️ **For Development Only**:
- Current setup allows CORS from all origins (`*`)
- API key is hardcoded in memory
- Session management is disabled

**For Production**:
- Restrict CORS origins to specific domains
- Use environment variables for API keys
- Implement proper database-backed key storage
- Use HTTPS/TLS
- Enable CSRF protection (if applicable)
- Implement key rotation policies

## Server Configuration

**Port**: 8085
**Protocol**: HTTP (Streamable)
**Type**: Sync
**MCP Endpoint**: `http://localhost:8085/mcp`

To change port, modify `application.properties`:
```properties
server.port=8085
```

## Testing

### Test with Inspector
1. Start the server
2. Open inspector in browser
3. Connect to `http://localhost:8085/mcp`
4. Use API Key: `myApiKey`

### Test with cURL
```bash
# List available tools
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

## Additional Resources

- Spring AI MCP Documentation: https://docs.spring.io/spring-ai/reference/api/mcp.html
- MCP Protocol Specification: https://spec.modelcontextprotocol.io/
- MCP Inspector: https://github.com/modelcontextprotocol/inspector


