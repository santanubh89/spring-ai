# ⚡ MCP Inspector Error 401 - ONE-LINE FIX

## 🔴 Problem
```
Code: 401 Unauthorized
Message: Error POSTing to endpoint
Reason: Wrong custom header format
```

---

## 🟢 Solution
```
CHANGE:  X-API-Key:mcp-ai-user
TO:      X-API-Key:myApiKey
```

---

## 📍 Where to Make the Change

**In MCP Inspector UI**:

1. Look for **"Custom Headers"** field
2. Replace entire value with: `X-API-Key:myApiKey`
3. Click **Connect**

---

## ✅ What Happens After Fix

| Component | Before | After |
|-----------|--------|-------|
| **Custom Header** | `X-API-Key:mcp-ai-user` | `X-API-Key:myApiKey` |
| **Response Code** | 401 ❌ | 200 ✅ |
| **Connection** | Error | Connected |
| **Tools Visible** | No | Yes |

---

## 🔑 API Key Format

```
What you sent:     X-API-Key:mcp-ai-user
                              ↑
                           (Just ID, no secret)
                   
What server needs: X-API-Key:myApiKey
                              ↑
                        (The secret part)

Server converts to: mcp-ai-user.myApiKey
                    ID        secret
```

---

## 🚀 Steps

1. **Update** header to `X-API-Key:myApiKey`
2. **Reconnect** in inspector
3. **Success** ✅

---

## 📚 Full Documentation

- **ERROR_401_FIX_GUIDE.md** → Detailed explanation
- **INSPECTOR_CUSTOM_HEADERS_FIX.md** → Header reference
- **ERROR_401_RESOLUTION.md** → Complete resolution guide

---

## 💡 Remember

- **ID** = `mcp-ai-user` (username)
- **Secret** = `myApiKey` (password)
- **Send** = Just the secret: `myApiKey`
- **Server** = Adds ID automatically

---

**That's it! Just change the header and reconnect.** 🎉


