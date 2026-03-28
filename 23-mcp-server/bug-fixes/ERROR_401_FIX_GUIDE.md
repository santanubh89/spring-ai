# 🔧 MCP Inspector Error 401 - FIXED

## 📋 Issue Summary

Your MCP Inspector shows error **401 Unauthorized** when connecting to the MCP server.

**Root Cause**: The custom header was sending only the ID instead of the secret.

---

## ❌ What Was Wrong

```
Inspector Custom Header:  X-API-Key:mcp-ai-user
                                    ↓
                          (Just the ID, no secret)
                                    ↓
                         Server expects ID.secret
                                    ↓
                              401 Unauthorized
```

---

## ✅ Solution: Update Custom Header

### Change This:
```
Custom Headers = X-API-Key:mcp-ai-user
```

### To This:
```
Custom Headers = X-API-Key:myApiKey
```

---

## 🎯 MCP Inspector Configuration

### Inspector Settings
| Setting | Value |
|---------|-------|
| **Transport Type** | Streamable HTTP |
| **URL** | http://localhost:8085/mcp |
| **Connection Type** | Via Proxy |
| **Custom Headers** | `X-API-Key:myApiKey` ← **CHANGE THIS** |

---

## 🔑 API Key Reference

Your API key consists of two parts:

```
┌─────────────────────────────────────────┐
│ Complete API Key Format                 │
├─────────────────────────────────────────┤
│                                         │
│  ID             Secret                  │
│  ↓              ↓                       │
│  mcp-ai-user . myApiKey                 │
│                                         │
└─────────────────────────────────────────┘
```

### What You Can Send to Inspector

**Option 1: Secret Only** (Recommended - Server adds ID automatically)
```
X-API-Key:myApiKey
→ Server converts to: mcp-ai-user.myApiKey
```

**Option 2: Complete ID.Secret** (Full format)
```
X-API-Key:mcp-ai-user.myApiKey
→ Server uses as is
```

**Option 3: ❌ ID Only** (INVALID - What you were doing)
```
X-API-Key:mcp-ai-user
→ Server rejects: 401 Unauthorized
```

---

## 📝 Step-by-Step Fix

### 1. Stop the Inspector (if running)
```bash
# Press Ctrl+C in the terminal where inspector is running
```

### 2. Update Custom Header in Inspector UI

**In the MCP Inspector Interface:**

Find the **"Custom Headers"** field and update:

**Before:**
```
X-API-Key:mcp-ai-user
```

**After:**
```
X-API-Key:myApiKey
```

### 3. Restart Inspector

```bash
npx @modelcontextprotocol/inspector
```

### 4. Reconnect to Server

In the inspector UI:
- URL: `http://localhost:8085/mcp`
- Click **"Connect"**

### 5. Verify Success

You should see:
- ✅ **No error 401**
- ✅ **Tools listed** (vega-latest-videos, echo, getCurrentUser)
- ✅ **Connection status: Connected**

---

## 🧪 Test Commands

### Verify with cURL

**Before Fix** (What you were doing):
```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key:mcp-ai-user" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```
Result: ❌ **401 Unauthorized**

**After Fix** (Correct):
```bash
curl -X POST http://localhost:8085/mcp \
  -H "X-API-Key:myApiKey" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```
Result: ✅ **200 OK with tools list**

---

## 📊 How It Works

### Authentication Flow (After Fix)

```
MCP Inspector Request
│
├─ Method: POST
├─ URL: http://localhost:8085/mcp
├─ Header: X-API-Key:myApiKey
└─ Body: {"jsonrpc": "2.0", "method": "tools/list"}
         │
         ↓
    Spring Boot Server
         │
         ├─ Receives: "myApiKey"
         ├─ Converter normalizes: "mcp-ai-user.myApiKey"
         ├─ Extracts: id="mcp-ai-user", secret="myApiKey"
         ├─ Validates against repository
         ├─ Match found ✅
         │
         ↓
    Security Filter: PASS
         │
         ↓
    MCP Handler
         │
    Returns: [
      { name: "vega-latest-videos" },
      { name: "echo" },
      { name: "getCurrentUser" }
    ]
         │
         ↓
    Response: 200 OK ✅
```

---

## 🔍 Under the Hood

### Security Configuration (What's Running)

The server has been updated to provide better error messages:

**If you send**: `X-API-Key:mcp-ai-user`
```
Error: "API Key format invalid: received ID only ('mcp-ai-user'). 
Expected format: 'secret' or 'id.secret'"
Response: 401 Unauthorized
```

**If you send**: `X-API-Key:myApiKey`
```
Converter: Normalizes to "mcp-ai-user.myApiKey"
Validator: Matches repository entry
Response: 200 OK ✅
```

---

## ✨ Summary

| Before | After |
|--------|-------|
| ❌ `X-API-Key:mcp-ai-user` | ✅ `X-API-Key:myApiKey` |
| 401 Unauthorized | 200 Connected |
| No tools accessible | All tools accessible |

---

## 🎯 Action Required

**Only one change needed in the MCP Inspector UI:**

Change custom header from:
```
X-API-Key:mcp-ai-user
```

To:
```
X-API-Key:myApiKey
```

Then reconnect. That's it! 🎉

---

## 📞 Troubleshooting

### Still Getting 401?

1. **Verify header exactly matches**:
   ```
   X-API-Key:myApiKey
   ```
   (with colon, no spaces)

2. **Server must be running**:
   ```bash
   cd 23-mcp-server
   .\mvnw.cmd spring-boot:run
   ```

3. **Check server logs for error message**:
   - Look for "BadCredentialsException"
   - Server will tell you what format it received

### Connection Refused?

1. Verify server is on port 8085
2. Check Windows Firewall allows port 8085
3. Verify URL is exactly: `http://localhost:8085/mcp`

### Server Not Starting?

1. Check port 8085 isn't in use
2. Verify Java 17+ installed
3. Check Maven build: `.\mvnw.cmd clean package`

---

## ✅ Checklist

- [ ] Updated custom header to `X-API-Key:myApiKey`
- [ ] Server is running on port 8085
- [ ] Inspector shows no 401 error
- [ ] Tools are listed in inspector
- [ ] Can call tools from inspector UI

Once all checked, you're ready to go! 🚀


