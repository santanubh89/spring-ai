# ⚡ Postman Testing - Quick Reference Card

## Setup (One-Time)

| Step | Value |
|------|-------|
| **URL** | `http://localhost:8085/mcp` |
| **Method** | POST |
| **Header 1** | `Content-Type: application/json` |
| **Header 2** | `X-API-Key: myApiKey` |

---

## Quick Test Requests

### 1️⃣ List All Tools
```json
{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}
```

### 2️⃣ Get Videos
```json
{"jsonrpc": "2.0", "id": 2, "method": "tools/call", "params": {"name": "vega-latest-videos"}}
```

### 3️⃣ Get Weather (Dubai)
```json
{"jsonrpc": "2.0", "id": 3, "method": "tools/call", "params": {"name": "weather-tools", "arguments": {"city": "Dubai"}}}
```

### 4️⃣ Book Travel (Paris)
```json
{"jsonrpc": "2.0", "id": 4, "method": "tools/call", "params": {"name": "travel-tools", "arguments": {"city": "Paris"}}}
```

---

## Expected Responses

All should return **200 OK**:

```json
{
  "jsonrpc": "2.0",
  "id": X,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "Response content here..."
      }
    ]
  }
}
```

---

## Troubleshooting

| Error | Fix |
|-------|-----|
| **401 Unauthorized** | Add header: `X-API-Key: myApiKey` |
| **400 Bad Request** | Verify JSON is valid |
| **Connection Refused** | Start server: `.\mvnw.cmd spring-boot:run` |
| **Tool Not Found** | Run "List All Tools" first |

---

## Testing Checklist

- [ ] Server running on port 8085
- [ ] Postman open
- [ ] URL set to `http://localhost:8085/mcp`
- [ ] Headers added (Content-Type, X-API-Key)
- [ ] Body is raw JSON
- [ ] All 4 tools tested
- [ ] Got 200 OK responses

---

## Cities to Try

**Weather Tool**:
- Dubai
- London
- New York
- Tokyo
- Sydney

**Travel Tool**:
- Paris
- Tokyo
- New York
- Sydney
- Barcelona

---

**That's it! Ready to test in Postman.** ✅


