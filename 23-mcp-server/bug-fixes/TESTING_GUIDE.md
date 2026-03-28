# Complete Testing Guide for MCP Inspector

## Overview
This guide provides step-by-step instructions to test and verify the MCP Inspector connection after the error 32001 fix.

---

## ✅ Prerequisite Checklist

Before testing, ensure:
- [ ] Java 17+ is installed
- [ ] Maven is installed
- [ ] Node.js and npm are installed
- [ ] Port 8085 is available (no other service using it)
- [ ] Windows Firewall allows port 8085 (if on Windows)

---

## 🧪 Test 1: Verify Server Startup

### Step 1: Navigate to Project Directory
```bash
cd C:\workspaces\learning\roadmap-2026\ai\spring-ai\23-mcp-server
```

### Step 2: Build the Project
```bash
mvn clean package
```

Expected output:
```
[INFO] BUILD SUCCESS
```

### Step 3: Start the Server
```bash
mvn spring-boot:run
```

Expected output (final lines):
```
2026-03-27T... INFO [...] : Starting Application using Java 17
2026-03-27T... INFO [...] : Started Application in X.XXX seconds
```

**✅ Server is running on http://localhost:8085**

---

## 🧪 Test 2: Test CORS Preflight (Most Critical)

This test verifies that the error 32001 fix is working.

### Using PowerShell/CMD
```powershell
$headers = @{
    "Origin" = "http://localhost:3000"
    "Access-Control-Request-Method" = "POST"
}
Invoke-WebRequest -Uri "http://localhost:8085/mcp" -Method OPTIONS -Headers $headers -Verbose
```

### Using cURL
```bash
curl -i -X OPTIONS http://localhost:8085/mcp \
  -H "Origin: http://localhost:3000" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: X-API-Key, Content-Type"
```

### Expected Response
```
HTTP/1.1 200 OK
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, OPTIONS
Access-Control-Allow-Headers: X-API-Key, Content-Type, *
Access-Control-Max-Age: 3600

(empty body)
```

**✅ CORS preflight is working - OPTIONS request succeeded with 200**

---

## 🧪 Test 3: Test API Key Authentication

### Test 3a: Request with Plain API Key Format

```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

### Test 3b: Request with Full API Key Format

```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: mcp-ai-user.myApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

### Expected Response (Both Should Succeed)
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "result": {
    "tools": [
      {
        "name": "vega-latest-videos",
        "description": "I will return Dan Vega's last 3 videos"
      },
      {
        "name": "echo",
        "description": "Echo back a message with timestamp"
      },
      {
        "name": "getCurrentUser",
        "description": "Get information about the currently authenticated user"
      }
    ]
  }
}
```

**✅ Both API key formats are accepted**

---

## 🧪 Test 4: Test Without API Key (Should Fail)

### Command
```bash
curl -X POST http://localhost:8085/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

### Expected Response
```
HTTP/1.1 401 Unauthorized
```

**✅ Requests without API key are properly rejected**

---

## 🧪 Test 5: Test with Wrong API Key (Should Fail)

### Command
```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: wrongApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

### Expected Response
```
HTTP/1.1 401 Unauthorized
```

**✅ Invalid API keys are properly rejected**

---

## 🧪 Test 6: Test MCP Tools

### Test 6a: Call vega-latest-videos Tool

```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/call",
    "params": {
      "name": "vega-latest-videos"
    }
  }'
```

### Expected Response
```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "Spring Security 7 Adds Multi-Factor Authentication (MFA)\n... (video details)"
      }
    ]
  }
}
```

### Test 6b: Call echo Tool

```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 3,
    "method": "tools/call",
    "params": {
      "name": "echo",
      "arguments": {
        "message": "Hello MCP Server"
      }
    }
  }'
```

### Expected Response
```json
{
  "jsonrpc": "2.0",
  "id": 3,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "[2026-03-27T...] Echo: Hello MCP Server"
      }
    ]
  }
}
```

### Test 6c: Call getCurrentUser Tool

```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key: myApiKey" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 4,
    "method": "tools/call",
    "params": {
      "name": "getCurrentUser"
    }
  }'
```

### Expected Response
```json
{
  "jsonrpc": "2.0",
  "id": 4,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "{\"name\":\"mcp-ai-user\",\"authenticated\":true,\"authorities\":[...]}"
      }
    ]
  }
}
```

**✅ All MCP tools are working correctly**

---

## 🧪 Test 7: Inspector Connection (Final Test)

### Step 1: Install MCP Inspector
```bash
npm install -g @modelcontextprotocol/inspector
# or use npx without installation:
npx @modelcontextprotocol/inspector
```

### Step 2: Start the Inspector
```bash
npx @modelcontextprotocol/inspector
```

Expected output:
```
Starting inspector...
Inspector is listening at: http://localhost:3000
```

### Step 3: Open Inspector in Browser
Open your browser to: `http://localhost:3000`

### Step 4: Configure Connection
In the inspector UI:
1. **URL**: `http://localhost:8085/mcp`
2. **API Key**: `myApiKey`
3. Click **"Connect"**

### Expected Result
- ✅ Connection succeeds (no error 32001)
- ✅ Tools are listed and available
- ✅ You can call each tool from the inspector UI

---

## 📊 Test Results Summary

Create a checklist to verify all tests pass:

```
✅ Test 1: Server Startup
   - Server starts successfully
   - Listening on port 8085

✅ Test 2: CORS Preflight
   - OPTIONS request returns 200
   - CORS headers are present
   - No more error 32001

✅ Test 3: API Key Authentication
   - Plain format (myApiKey) works
   - Full format (mcp-ai-user.myApiKey) works

✅ Test 4: Reject No API Key
   - Returns 401 Unauthorized

✅ Test 5: Reject Wrong API Key
   - Returns 401 Unauthorized

✅ Test 6: MCP Tools
   - vega-latest-videos tool works
   - echo tool works
   - getCurrentUser tool works

✅ Test 7: Inspector Connection
   - Connection established
   - No error 32001
   - All tools accessible in UI
```

---

## 🔧 Troubleshooting

### Issue: Server Won't Start

**Error**: `Port 8085 already in use`

**Solution**:
```bash
# Find process using port 8085
netstat -ano | findstr :8085

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

### Issue: CORS Preflight Still Fails

**Error**: `Access-Control-Allow-Origin` header not present

**Solution**:
1. Verify the SecurityFilterChain includes OPTIONS handling
2. Check `corsConfigurationSource()` bean is configured
3. Restart the server

### Issue: Error 32001 Still Appears

**Error**: `Authorization error when sending message`

**Solution**:
1. Verify `X-API-Key` header is being sent
2. Check API key value is exactly `myApiKey`
3. Verify server logs for detailed error
4. Try full format: `X-API-Key: mcp-ai-user.myApiKey`

### Issue: 401 Unauthorized on All Requests

**Solution**:
1. Check API key is in request header
2. Verify header name is exactly `X-API-Key` (case-sensitive)
3. Check server logs for BadCredentialsException
4. Ensure API key value matches repository (should be `myApiKey`)

### Issue: Inspector Can't Reach Server

**Error**: `Connection refused` or `Failed to fetch`

**Solution**:
1. Verify server is running: `curl http://localhost:8085/`
2. Check port is correct (should be 8085, not 8080)
3. Check Windows Firewall allows port 8085
4. Try localhost vs 127.0.0.1

---

## 🎯 Success Criteria

All of the following must be true:

- ✅ Server starts and runs on port 8085
- ✅ CORS preflight (OPTIONS) requests return 200
- ✅ API key authentication works
- ✅ Invalid/missing API keys are rejected
- ✅ All MCP tools are callable
- ✅ Inspector connects without error 32001
- ✅ Tools are visible and callable in inspector UI

---

## 📝 Notes

- **Development Only**: This configuration is for local development
- **Production**: Add HTTPS, restrict CORS, secure API key storage
- **Logs**: Check Spring Boot console output for detailed error messages
- **Windows Firewall**: May need to explicitly allow port 8085

---

## 🎉 You're Ready!

If all tests pass, your MCP server is properly configured and ready for use with the MCP Inspector tool.

For additional help, check the other documentation files:
- `MCP_INSPECTOR_SETUP.md` - Complete setup guide
- `QUICK_REFERENCE.md` - Quick lookup
- `CHANGES_MADE.md` - Detailed changes


