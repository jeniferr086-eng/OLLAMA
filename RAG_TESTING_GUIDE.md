# 🧪 RAG TESTING GUIDE

## Quick Test Commands

### Test 1: Original Three Features (NOW WITH RAG!)

```powershell
# 1. Debug with RAG
Invoke-RestMethod -Uri http://localhost:8081/assistant/debug `
  -Method Post -ContentType "application/json" `
  -Body '{"stacktrace":"java.lang.NullPointerException at line 45"}' `
  -TimeoutSec 120

# 2. SQL with RAG
Invoke-RestMethod -Uri http://localhost:8081/assistant/sql `
  -Method Post -ContentType "application/json" `
  -Body '{"requirement":"Get all users from 2025"}' `
  -TimeoutSec 120

# 3. Explain API with RAG
Invoke-RestMethod -Uri http://localhost:8081/assistant/explain-api `
  -Method Post -ContentType "application/json" `
  -Body '{"code":"@GetMapping public List<User> getUsers()"}' `
  -TimeoutSec 120
```

---

### Test 2: View Knowledge Base

```powershell
# See all documents in knowledge base
Invoke-RestMethod -Uri http://localhost:8081/assistant/rag/knowledge-base `
  -Method Get | ConvertTo-Json -Depth 10
```

Expected: 10+ documents with titles, content, and tags

---

### Test 3: Search Knowledge Base

```powershell
# Search for Spring Boot documents
$body = @{query = "spring boot"} | ConvertTo-Json

Invoke-RestMethod -Uri http://localhost:8081/assistant/rag/retrieve `
  -Method Post -ContentType "application/json" -Body $body
```

Expected: Spring Boot related documents

---

### Test 4: Add Custom Document

```powershell
# Add your own knowledge to the base
$body = @{
    id = "my-app"
    title = "My Application Architecture"
    content = "Our system uses Spring Boot with PostgreSQL. Users table stores id, email, created_at."
    tags = @("architecture", "database", "schema")
} | ConvertTo-Json

Invoke-RestMethod -Uri http://localhost:8081/assistant/rag/add-document `
  -Method Post -ContentType "application/json" -Body $body
```

Expected: Success message with document ID

---

### Test 5: Debug RAG Augmentation

```powershell
# See how your prompt gets augmented
$body = @{
    query = "How to query multiple users?"
    systemPrompt = "You are a database expert"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri http://localhost:8081/assistant/rag/augment-prompt `
  -Method Post -ContentType "application/json" -Body $body

Write-Host "Original Query:"
Write-Host $response.originalQuery
Write-Host "`nAugmented Prompt:"
Write-Host $response.augmentedPrompt
```

Expected: Original query + system prompt + retrieved context + instructions

---

## 📊 What to Observe

### When Testing Debug Feature:
- Context about "Java Exception Handling" appears in response
- Answer includes recommendations based on context
- More accurate root cause analysis

### When Testing SQL Feature:
- Context about "SQL Basics" and "Advanced Queries" included
- Generated SQL follows best practices from context
- Better query structure and optimization

### When Testing Explain Feature:
- Context about "@GetMapping" and "RESTful API Design"
- Explanation includes references to Spring concepts
- More comprehensive and accurate explanation

### When Testing RAG Retrieval:
- See relevance scores for each document
- Understand which documents matched your query
- See how documents were ranked

### When Testing Augmented Prompt:
- View exactly what gets sent to Ollama
- See retrieved context sections
- Understand how RAG augments the prompt

---

## ✅ EXPECTED OUTCOMES

| Test | Expected Result |
|------|-----------------|
| Debug | Analyzes stacktrace with Java context |
| SQL | Generates SQL with database best practices |
| Explain | Explains code with Spring Boot context |
| Knowledge Base | Returns 10+ documents |
| Retrieve | Returns matching documents with scores |
| Add Document | Confirms document added successfully |
| Augment Prompt | Shows context-enriched prompt |

---

## 🎯 TESTING SCENARIOS

### Scenario 1: Spring Boot Question
```
Query: "Explain @PostMapping"
Expected: Context retrieved for "Spring Web Controllers" and "RESTful API Design"
Result: Response includes @PostMapping usage, HTTP POST method, and REST best practices
```

### Scenario 2: Database Question
```
Query: "How to join tables efficiently"
Expected: Context retrieved for "Advanced SQL Queries" and "SQL Basics"
Result: Response includes JOIN types, query optimization tips
```

### Scenario 3: Error Analysis
```
Query: "NullPointerException in UserService"
Expected: Context retrieved for "Java Exception Handling"
Result: Response suggests null checks, provides fix recommendations
```

### Scenario 4: Custom Domain Knowledge
After adding custom document:
```
Query: "Query my application users"
Expected: Context includes your custom document
Result: Response tailored to your application structure
```

---

## 🔍 DEBUGGING RAG

If RAG isn't working as expected:

1. **Check if documents are retrievable**:
```powershell
Invoke-RestMethod http://localhost:8081/assistant/rag/knowledge-base
```

2. **Test retrieval with your query**:
```powershell
Invoke-RestMethod -Uri http://localhost:8081/assistant/rag/retrieve `
  -Method Post -Body '{"query":"your query"}' -ContentType application/json
```

3. **See augmented prompt**:
```powershell
Invoke-RestMethod -Uri http://localhost:8081/assistant/rag/augment-prompt `
  -Method Post -Body '{"query":"your query"}' -ContentType application/json
```

4. **Check backend logs** for RAG activity:
Look for lines containing "RAG:" in the console output

---

## 📈 PERFORMANCE TESTING

### Response Times with RAG

```
Without RAG:  10-30 seconds (Ollama only)
With RAG:     11-32 seconds (1-2 sec for RAG + Ollama)

RAG Overhead:  ~1-2 seconds (document search + augmentation)
```

### Scalability

- Knowledge base: 10 docs → negligible overhead
- Knowledge base: 100 docs → <100ms search
- Knowledge base: 1000 docs → <500ms search

---

## 🎓 LEARNING PATH

1. **Start**: Use original three features with RAG
2. **Explore**: View knowledge base contents
3. **Search**: Try different queries to find relevant docs
4. **Extend**: Add custom documents for your domain
5. **Debug**: Use augment-prompt to understand RAG process
6. **Optimize**: Consider advanced retrieval methods

---

## 📝 NOTES

- RAG is **enabled by default** for all three main features
- You can **add custom documents** anytime
- **Knowledge base is in-memory** (resets on restart)
- For **persistent KB**, save to database
- **Similarity scoring** can be improved with ML models

---

**Your RAG system is ready for comprehensive testing!** 🚀


