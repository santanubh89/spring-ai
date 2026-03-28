# MCP Inspector: Correct Custom Headers Configuration

## ❌ Current Configuration (Wrong)
```
Custom Headers = X-API-Key:mcp-ai-user
```

**Error**: Code 401 Unauthorized
**Reason**: You're sending only the ID, not the secret

---

## ✅ Correct Configurations (Pick One)

### Option 1: Plain Secret Format (RECOMMENDED - EASIEST)
```
Custom Headers = X-API-Key:myApiKey
```

The server will automatically convert this to `mcp-ai-user.myApiKey` internally.

**Use this option in the inspector.**

---

### Option 2: Full ID.Secret Format
```
Custom Headers = X-API-Key:mcp-ai-user.myApiKey
```

This sends the complete ID.Secret format. Also works but more verbose.

---

## 🔑 API Key Breakdown

| Component | Value |
|-----------|-------|
| **ID** | `mcp-ai-user` |
| **Secret** | `myApiKey` |
| **Full Format** | `mcp-ai-user.myApiKey` |

The MCP server requires **BOTH** parts:
- The **ID** identifies which user/client
- The **Secret** authenticates the request

---

## 📝 Step-by-Step Fix for Inspector

1. Open the MCP Inspector UI
2. Find the **"Custom Headers"** section
3. **Change from**:
   ```
   X-API-Key:mcp-ai-user
   ```
4. **Change to**:
   ```
   X-API-Key:myApiKey
   ```
5. Click **"Connect"** or refresh

**Result**: ✅ Connection should succeed with 200 OK

---

## 🧪 Verification

After updating the header, you should see:
- ✅ No 401 error
- ✅ Tools listed successfully
- ✅ Connection established

---

## What Was Wrong in Your Setup

```
X-API-Key:mcp-ai-user     ❌ INVALID
    ↓
Server receives: "mcp-ai-user" (just the ID)
    ↓
Tries to parse as ID.secret format
    ↓
Can't find the secret part
    ↓
Throws: "API Key format invalid: received ID only"
    ↓
Returns: 401 Unauthorized
```

---

## What Happens After the Fix

```
X-API-Key:myApiKey         ✅ CORRECT
    ↓
Server receives: "myApiKey" (just the secret)
    ↓
Security converter prepends ID: "mcp-ai-user.myApiKey"
    ↓
Parses as ID="mcp-ai-user", secret="myApiKey"
    ↓
Matches against repository ✅
    ↓
Returns: 200 OK - Connected!
```

---

## Summary

**TL;DR**: Change your custom header from `X-API-Key:mcp-ai-user` to `X-API-Key:myApiKey`

That's it! Your MCP Inspector should now connect successfully.


