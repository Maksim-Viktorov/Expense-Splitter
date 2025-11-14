# API Endpoints Documentation

This document describes the current backend endpoints for easy integration with the frontend. Update as needed.

## Base URL
`/api`

## Authentication
Blank currently

---

## 1. To create a temporary session (This will evolve into database sessions, but endpoint address should remain the same)

### **POST [/api/sessions](http://localhost:8080/api/bill-split/createSession)**
Creates a new session. The Session ID will start from 1 and increases every time you call this endpoint.

**Response:**
- 200 OK 
---

### **POST http://localhost:8080/api/bill-split/createSession/{id}
Creates a new session. With this POST you can decide the session ID yourself, but the ID must be a number.

**Response:**
- 200 OK

---

## 2. Expenses

### **GET /api/sessions/{sessionId}/expenses**
Returns all expenses belonging to a session.

**Response:**
- 200 OK — List of expenses

---

### **POST (http://localhost:8080/api/bill-split/{sessionID}/expenses)**
Adds a new expense to a session.
In the headers, add a key-value pair : Content-Type : application/json.
And send a json in the same format as below:
**Body:**
```json
{
  "payer": "Alice",
  "participants": ["Alice", "Bob", "Charlie"],
  "amount": 120
}
```

**Response:**
- 200 OK

---

## 3. Balances / Settlement

### **GET (http://localhost:8080/api/bill-split/{sessionId}/getNet)**
Returns each user's net balance. This calculates net balance of each member regarding all the expenses added to the session.

**Response:**
```json
{
  "Bob": -40.0,
  "Alice": 80.0,
  "Charlie": -40.0
}
```

---

### **GET (http://localhost:8080/api/bill-split/{sessionId}/getNet)**
Returns the minimum settlement transactions.

**Response:**
```json
[
    {
        "fromAccount": "Bob",
        "toAccount": "Alice",
        "amount": 40.0
    },
    {
        "fromAccount": "Charlie",
        "toAccount": "Alice",
        "amount": 40.0
    }
]
```

---
## 4. Exchange Rates

### Get http://localhost:8080/api/exchange-rate/EUR/GBP
You can replace EUR and GBP to any currency as you wish.
Returns a double that represents exchange rate.

**Response**
0.8834.

## 5. Gemini 

### Get http://localhost:8080/api/gemini/any thoughts
You can replace "any thoughts" to a short text as you wish.
Returns a json as below

**Response**
```json
{
  "candidates": [
    {
      "content": {
        "parts": [
          {
            "text": "That's a very open-ended question! To give you something useful, could you tell me what you're interested in, or what's on your mind?\n\nFor example, are you looking for thoughts on:\n\n*   A specific topic (science, history, current events, technology, arts, etc.)?\n*   A personal dilemma or problem?\n*   A philosophical concept?\n*   Just something random to ponder?\n\nIn the absence of a specific prompt, I'm always \"thinking\" about how best to understand and respond to user queries, and the incredible potential for new discoveries and connections in the world around us.\n\nSo, what's on *your* mind?"
          }
        ],
        "role": "model"
      },
      "finishReason": "STOP",
      "index": 0
    }
  ],
  "usageMetadata": {
    "promptTokenCount": 2,
    "candidatesTokenCount": 146,
    "totalTokenCount": 1283,
    "promptTokensDetails": [
      {
        "modality": "TEXT",
        "tokenCount": 2
      }
    ],
    "thoughtsTokenCount": 1135
  },
  "modelVersion": "gemini-2.5-flash",
  "responseId": "Y4QXabXmKY6wnsEPnIuhmQ8"
}
```




(Feel free to add more sections such as Users, Auth, Health Check, etc.)

