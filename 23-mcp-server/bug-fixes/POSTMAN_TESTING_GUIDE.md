# Testing MCP Server with Postman - Complete Guide

## Overview

Yes, you can definitely test your MCP server using Postman! The MCP server uses JSON-RPC protocol over HTTP, which is perfect for Postman testing.

---

## Prerequisites

1. **Postman** installed on your machine
2. **MCP Server running** on `http://localhost:8085`
3. **API Key**: `myApiKey`

---

## Getting Started with Postman

### Step 1: Start Your MCP Server

```bash
cd C:\workspaces\learning\roadmap-2026\ai\spring-ai\23-mcp-server
.\mvnw.cmd spring-boot:run
```

Wait for the message:
```
Started Application in X.XXX seconds
```

### Step 2: Open Postman

- Launch Postman
- Create a new Request or Collection

---

## Basic Setup

### Endpoint URL
```
http://localhost:8085/mcp
```

### HTTP Method
```
POST
```

### Headers (Add These)

| Key | Value |
|-----|-------|
| Content-Type | application/json |
| X-API-Key | myApiKey |

---

## Testing Available MCP Tools

### Tool 1: List All Tools

**What it does**: Returns all available tools in your MCP server

**Request Body** (Raw JSON):
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/list"
}
```

**Steps in Postman**:
1. Set URL: `http://localhost:8085/mcp`
2. Set Method: `POST`
3. Go to Headers tab:
   - Add `Content-Type: application/json`
   - Add `X-API-Key: myApiKey`
4. Go to Body tab:
   - Select `raw`
   - Select `JSON` from dropdown
   - Paste the JSON above
5. Click **Send**

**Expected Response** (200 OK):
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
        "name": "weather-tools",
        "description": "This will return current weather of a city"
      },
      {
        "name": "travel-tools",
        "description": "This will book travel to a city"
      }
    ]
  }
}
```

---

### Tool 2: Get Vega's Latest Videos

**Request Body**:
```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "vega-latest-videos"
  }
}
```

**Expected Response** (200 OK):
```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "Spring Security 7 Adds Multi-Factor Authentication (MFA)\nWe'll build a complete example...\nhttps://www.youtube.com/watch?v=KmNAqlaKwjw\n\nJDK 26: Final Will Actually Mean Final Now\n...\nhttps://www.youtube.com/watch?v=j-y0m6j6TBc\n\nHow to Secure your MCP Servers...\nhttps://www.youtube.com/watch?v=Xiw4bMD3SOg"
      }
    ]
  }
}
```

---

### Tool 3: Get Weather for a City

**Request Body**:
```json
{
  "jsonrpc": "2.0",
  "id": 3,
  "method": "tools/call",
  "params": {
    "name": "weather-tools",
    "arguments": {
      "city": "Dubai"
    }
  }
}
```

**Expected Response** (200 OK):
```json
{
  "jsonrpc": "2.0",
  "id": 3,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "Hot & mostly sunny day\nHigh: 36°C | Feels like: ~40°C\nUV Index: 10 (Very High ☀️)\nWind: SSW 13–15 km/h, gusts up to 30 km/h\n..."
      }
    ]
  }
}
```

**Try with different cities**:
- `city: "New York"`
- `city: "London"`
- `city: "Tokyo"`

---

### Tool 4: Book Travel to a City

**Request Body**:
```json
{
  "jsonrpc": "2.0",
  "id": 4,
  "method": "tools/call",
  "params": {
    "name": "travel-tools",
    "arguments": {
      "city": "Paris"
    }
  }
}
```

**Expected Response** (200 OK):
```json
{
  "jsonrpc": "2.0",
  "id": 4,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "Flight booked for Paris on 1st of Jan - Emirates\nHotels booked at JW Marriott\nLocal transportation arranged with Uber\nDinner reservations also done - check whatsapp."
      }
    ]
  }
}
```

---

## Complete Postman Collection JSON

Save this as a `.json` file and import it into Postman for quick testing:

```json
{
  "info": {
    "name": "MCP Server Tests",
    "description": "Collection for testing MCP Server with JSON-RPC",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "List All Tools",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          },
          {
            "key": "X-API-Key",
            "value": "myApiKey"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"jsonrpc\": \"2.0\",\n  \"id\": 1,\n  \"method\": \"tools/list\"\n}"
        },
        "url": {
          "raw": "http://localhost:8085/mcp",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8085",
          "path": ["mcp"]
        }
      }
    },
    {
      "name": "Get Vega's Videos",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          },
          {
            "key": "X-API-Key",
            "value": "myApiKey"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"jsonrpc\": \"2.0\",\n  \"id\": 2,\n  \"method\": \"tools/call\",\n  \"params\": {\n    \"name\": \"vega-latest-videos\"\n  }\n}"
        },
        "url": {
          "raw": "http://localhost:8085/mcp",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8085",
          "path": ["mcp"]
        }
      }
    },
    {
      "name": "Get Weather",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          },
          {
            "key": "X-API-Key",
            "value": "myApiKey"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"jsonrpc\": \"2.0\",\n  \"id\": 3,\n  \"method\": \"tools/call\",\n  \"params\": {\n    \"name\": \"weather-tools\",\n    \"arguments\": {\n      \"city\": \"Dubai\"\n    }\n  }\n}"
        },
        "url": {
          "raw": "http://localhost:8085/mcp",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8085",
          "path": ["mcp"]
        }
      }
    },
    {
      "name": "Book Travel",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          },
          {
            "key": "X-API-Key",
            "value": "myApiKey"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"jsonrpc\": \"2.0\",\n  \"id\": 4,\n  \"method\": \"tools/call\",\n  \"params\": {\n    \"name\": \"travel-tools\",\n    \"arguments\": {\n      \"city\": \"Paris\"\n    }\n  }\n}"
        },
        "url": {
          "raw": "http://localhost:8085/mcp",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8085",
          "path": ["mcp"]
        }
      }
    }
  ]
}
```

---

## Step-by-Step: Testing in Postman

### Using the Collection

1. **Copy the JSON above** (complete collection)
2. **In Postman**:
   - Click **Import** button
   - Select **Raw text** tab
   - Paste the JSON
   - Click **Import**
3. **You'll see all 4 requests ready to test**
4. **Click any request and press Send**

### Manual Testing

If you prefer to create requests manually:

1. **Create New Request**
2. **Set URL**: `http://localhost:8085/mcp`
3. **Set Method**: `POST`
4. **Add Headers**:
   - `Content-Type: application/json`
   - `X-API-Key: myApiKey`
5. **Add Body** (raw JSON)
6. **Click Send**

---

## Response Codes to Expect

| Status | Meaning |
|--------|---------|
| **200 OK** | Request successful, tool executed |
| **401 Unauthorized** | Wrong API key or missing header |
| **400 Bad Request** | Invalid JSON-RPC format |
| **500 Internal Server Error** | Server error |

---

## Common Issues & Solutions

### Issue 1: 401 Unauthorized

**Problem**: Getting 401 when sending request

**Solution**:
- ✅ Verify `X-API-Key: myApiKey` header is present
- ✅ Check it's spelled exactly: `myApiKey` (case-sensitive)
- ✅ Verify `Content-Type: application/json` is set

### Issue 2: 400 Bad Request

**Problem**: Getting 400 error

**Solution**:
- ✅ Verify JSON is valid (use online JSON validator)
- ✅ Check `jsonrpc: "2.0"` is present
- ✅ Verify `method` name is correct
- ✅ Verify `params` object structure matches tool requirements

### Issue 3: Connection Refused

**Problem**: "Connection refused" error

**Solution**:
- ✅ Make sure server is running: `.\mvnw.cmd spring-boot:run`
- ✅ Verify URL is correct: `http://localhost:8085/mcp`
- ✅ Check port 8085 is not blocked by firewall

### Issue 4: Tool Not Found

**Problem**: Getting error about tool not existing

**Solution**:
- ✅ First run "List All Tools" request to see available tools
- ✅ Verify the tool name matches exactly (case-sensitive)

---

## Advanced Testing

### Test with Different Parameters

**Weather Tool - Try Different Cities**:
```json
{
  "jsonrpc": "2.0",
  "id": 5,
  "method": "tools/call",
  "params": {
    "name": "weather-tools",
    "arguments": {
      "city": "London"
    }
  }
}
```

**Travel Tool - Try Different Cities**:
```json
{
  "jsonrpc": "2.0",
  "id": 6,
  "method": "tools/call",
  "params": {
    "name": "travel-tools",
    "arguments": {
      "city": "New York"
    }
  }
}
```

### Test Error Scenarios

**Missing Required Parameter**:
```json
{
  "jsonrpc": "2.0",
  "id": 7,
  "method": "tools/call",
  "params": {
    "name": "weather-tools",
    "arguments": {}
  }
}
```

Expected: Error response

**Invalid Tool Name**:
```json
{
  "jsonrpc": "2.0",
  "id": 8,
  "method": "tools/call",
  "params": {
    "name": "non-existent-tool"
  }
}
```

Expected: Error response

---

## Postman Tips & Tricks

### 1. Save Requests in Variables

Create environment variables for reuse:

**Variable Name**: `api_key`
**Value**: `myApiKey`

Then in request header:
```
X-API-Key: {{api_key}}
```

**Variable Name**: `base_url`
**Value**: `http://localhost:8085`

Then in URL:
```
{{base_url}}/mcp
```

### 2. View Response Times

Check the **Response** tab to see:
- ✅ Response time (bottom right)
- ✅ Response size
- ✅ Status code

### 3. Pretty Print JSON

The response is automatically formatted. Click the **Pretty** button to ensure it's readable.

### 4. Use Pre-request Scripts (Optional)

Add timestamps or dynamic data before sending:

```javascript
pm.environment.set("timestamp", new Date().toISOString());
```

### 5. Set Up Tests (Optional)

Verify response automatically:

```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has result", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('result');
});
```

---

## Testing Workflow

### Recommended Order

1. **Start Server**
   ```bash
   .\mvnw.cmd spring-boot:run
   ```

2. **Test List Tools** (verify server is responding)
   ```json
   {"jsonrpc": "2.0", "id": 1, "method": "tools/list"}
   ```

3. **Test Each Tool** (with different parameters)
   - vega-latest-videos
   - weather-tools (try: Dubai, London, New York)
   - travel-tools (try: Paris, Tokyo, Sydney)

4. **Test Error Cases** (wrong API key, missing params, etc.)

5. **Test Performance** (check response times)

---

## Full Example: Testing Everything

### Request 1: Verify Connection
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/list"
}
```

### Request 2: Get Videos
```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "vega-latest-videos"
  }
}
```

### Request 3: Weather in Dubai
```json
{
  "jsonrpc": "2.0",
  "id": 3,
  "method": "tools/call",
  "params": {
    "name": "weather-tools",
    "arguments": {"city": "Dubai"}
  }
}
```

### Request 4: Travel to Paris
```json
{
  "jsonrpc": "2.0",
  "id": 4,
  "method": "tools/call",
  "params": {
    "name": "travel-tools",
    "arguments": {"city": "Paris"}
  }
}
```

All should return **200 OK** with result content.

---

## Summary

✅ **Yes, you can test with Postman!**

- HTTP POST to `http://localhost:8085/mcp`
- Add headers: `Content-Type: application/json` and `X-API-Key: myApiKey`
- Send JSON-RPC formatted requests
- Get instant responses with all tool outputs

**Start with the collection JSON provided above - it has all 4 tools pre-configured!**


