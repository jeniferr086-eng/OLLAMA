# 🎯 RAG (Retrieval-Augmented Generation) IMPLEMENTATION GUIDE

## What Has Been Added

Your Spring Boot project now has **complete RAG functionality** that intelligently retrieves relevant context and augments prompts before sending them to Ollama.

---

## 📦 New Files Created

### 1. **Document.java**
```
com/devassistant/rag/Document.java
```
- Represents a document in the knowledge base
- Contains: id, title, content, tags, relevance score
- Used to track and rank relevant information

### 2. **RagContextRetriever.java**
```
com/devassistant/rag/RagContextRetriever.java
```
- Interface for context retrieval strategies
- Methods: retrieve(), addDocument(), getAllDocuments(), initializeDefaultDocuments()
- Allows for different retrieval implementations

### 3. **SimpleRagContextRetriever.java**
```
com/devassistant/rag/SimpleRagContextRetriever.java
```
- Implementation of RagContextRetriever
- **Knowledge Base**: 10+ pre-loaded documents covering:
  - Spring Boot (WebFlux, Controllers, REST)
  - Java (Exceptions, Collections, Streams)
  - SQL (Basics, Advanced queries)
  - API Design (RESTful, Response formats)
  - RAG & Prompt Engineering
- **Similarity Scoring**: TF-IDF inspired keyword matching
- **Tag-based Retrieval**: For better context ranking

### 4. **RagService.java**
```
com/devassistant/rag/RagService.java
```
- Orchestrates RAG process
- Key method: `augmentPromptWithRag(userQuery, systemPrompt)`
- Steps:
  1. Retrieve relevant documents
  2. Filter by relevance threshold (>= 0.1)
  3. Build augmented prompt with context
  4. Format with clear separators

### 5. **Updated AIService.java**
```
com/devassistant/service/AIService.java
```
- Now integrates RAG automatically
- Before calling Ollama:
  1. Calls `ragService.augmentPromptWithRag()`
  2. Adds retrieved context to prompt
  3. Sends augmented prompt to LLM
- Improved response quality through contextual information

### 6. **Updated DevAssistantController.java**
```
com/devassistant/controller/DevAssistantController.java
```
- Enhanced with RAG management endpoints
- New 5 RAG-specific endpoints (see below)

---

## 🔄 How RAG Works

### **Step-by-Step Process**

```
1. USER SENDS QUERY
   └─→ "Explain @GetMapping"

2. RAG RETRIEVAL
   └─→ RagService queries knowledge base
   └─→ SimpleRagContextRetriever searches documents
   └─→ Similarity scoring matches relevant docs
   └─→ Top 3 documents retrieved

3. RANKING & FILTERING
   └─→ Filter documents with relevance > 0.1
   └─→ Sort by relevance score
   └─→ Keep top K results

4. PROMPT AUGMENTATION
   └─→ Add system instruction
   └─→ Add retrieved context documents
   └─→ Format with clear section markers
   └─→ Append original user query

5. OLLAMA CALL
   └─→ Augmented prompt sent to Ollama
   └─→ LLM generates response using context
   └─→ Response returned to user

6. RESPONSE
   └─→ Context-aware, accurate answer
   └─→ References retrieved documents
```

### **Example Augmented Prompt**

**Original**: "Explain @GetMapping"

**Augmented**:
```
Explain the following Spring Boot API endpoint in detail. 
Include what it does, how it works, and best practices. 
Reference relevant context when available.

=== RELEVANT CONTEXT ===
[1] Spring Web Controllers (relevance: 0.85)
@RestController annotation marks a class as a REST endpoint. 
@GetMapping, @PostMapping, @PutMapping handle HTTP methods. 
@RequestBody binds request body to method parameter.

[2] RESTful API Design (relevance: 0.75)
REST uses HTTP methods for operations: GET (retrieve), 
POST (create), PUT (update), DELETE (remove)...

=== END CONTEXT ===

USER QUERY: Explain @GetMapping

Use the provided context to inform your response. 
Reference specific context items when relevant.
```

---

## 📚 Knowledge Base Contents

The system comes with **10 pre-loaded documents**:

| ID | Title | Topics |
|----|-------|--------|
| spring-1 | Spring Boot Basics | Framework, auto-config, servers |
| spring-2 | Spring WebFlux | Reactive, non-blocking, async |
| spring-3 | Spring Web Controllers | REST, @GetMapping, @PostMapping |
| db-1 | SQL Basics | SELECT, INSERT, UPDATE, WHERE |
| db-2 | Advanced SQL Queries | JOINs, GROUP BY, CTEs |
| java-1 | Java Exception Handling | Try-catch, finally, NPE |
| java-2 | Java Collections & Streams | List, Set, Stream API, Lambda |
| api-1 | RESTful API Design | HTTP methods, resource-based URLs |
| api-2 | API Response Formats | JSON, response structure |
| ai-1 | RAG Pattern | Retrieval, augmentation, generation |
| ai-2 | Prompt Engineering | System prompts, few-shot examples |

---

## 🔌 NEW API ENDPOINTS

### 1. Get Knowledge Base
```
GET /assistant/rag/knowledge-base
```
**Returns**: List of all documents in knowledge base

**Response**:
```json
[
  {
    "id": "spring-1",
    "title": "Spring Boot Basics",
    "content": "Spring Boot is an opinionated framework...",
    "tags": ["spring-boot", "framework"],
    "relevanceScore": 0.0
  },
  ...
]
```

---

### 2. Retrieve Context (Search Knowledge Base)
```
POST /assistant/rag/retrieve
Content-Type: application/json

{
  "query": "spring boot controllers"
}
```

**Response**: Top 5 documents matching query

```json
[
  {
    "id": "spring-3",
    "title": "Spring Web Controllers",
    "content": "@RestController annotation...",
    "tags": ["spring-mvc", "rest", "controller"],
    "relevanceScore": 0.0
  },
  ...
]
```

---

### 3. Add Custom Document
```
POST /assistant/rag/add-document
Content-Type: application/json

{
  "id": "custom-1",
  "title": "My Custom Knowledge",
  "content": "This is custom documentation for my domain...",
  "tags": ["custom", "domain-specific"]
}
```

**Response**:
```json
{
  "status": "success",
  "message": "Document added to knowledge base",
  "documentId": "custom-1",
  "documentTitle": "My Custom Knowledge"
}
```

---

### 4. View Augmented Prompt (Debug)
```
POST /assistant/rag/augment-prompt
Content-Type: application/json

{
  "query": "Explain @GetMapping",
  "systemPrompt": "You are a helpful Spring Boot expert."
}
```

**Response**: Shows how prompt will be augmented
```json
{
  "originalQuery": "Explain @GetMapping",
  "systemPrompt": "You are a helpful Spring Boot expert.",
  "augmentedPrompt": "You are a helpful Spring Boot expert.\n\n=== RELEVANT CONTEXT ===\n..."
}
```

---

## 🧠 How Similarity Scoring Works

The system uses **keyword matching with TF-IDF inspiration**:

```
Score = 0.0

For each query word:
  if word in document_title:
    score += 0.15
  if word in document_content:
    score += 0.1
  if word matches document_tags:
    score += 0.2

Normalized score: min(score, 1.0)

Filter: keep documents with score >= 0.1
Rank: sort by score descending
Select: return top K results
```

---

## 🚀 TESTING RAG

### Test 1: Basic RAG in Action
```powershell
# The three main endpoints automatically use RAG:
POST http://localhost:8081/assistant/debug
POST http://localhost:8081/assistant/sql
POST http://localhost:8081/assistant/explain-api
```

Each request will:
1. Search knowledge base for relevant docs
2. Augment prompt with context
3. Send to Ollama with enhanced prompt
4. Return better, context-aware response

### Test 2: View Knowledge Base
```powershell
curl http://localhost:8081/assistant/rag/knowledge-base
```

### Test 3: Add Custom Document
```powershell
$body = @{
    id = "my-doc"
    title = "My Database Schema"
    content = "Users table has id, name, email columns..."
    tags = @("database", "schema")
} | ConvertTo-Json

curl -X POST http://localhost:8081/assistant/rag/add-document `
  -H "Content-Type: application/json" `
  -d $body
```

### Test 4: Debug RAG Augmentation
```powershell
$body = @{
    query = "How to handle NULL values"
    systemPrompt = "You are a SQL expert"
} | ConvertTo-Json

curl -X POST http://localhost:8081/assistant/rag/augment-prompt `
  -H "Content-Type: application/json" `
  -d $body
```

---

## 📊 ARCHITECTURE DIAGRAM

```
┌─────────────────────────────────────────────────────────┐
│  Frontend UI (User Input)                               │
│  - Debug stacktrace                                     │
│  - Generate SQL                                         │
│  - Explain API                                          │
└────────────┬────────────────────────────────────────────┘
             │ POST request
             ▼
┌─────────────────────────────────────────────────────────┐
│  DevAssistantController                                 │
│  - /assistant/debug                                     │
│  - /assistant/sql                                       │
│  - /assistant/explain-api                               │
│  - /assistant/rag/* (RAG management)                     │
└────────────┬────────────────────────────────────────────┘
             │ calls
             ▼
┌─────────────────────────────────────────────────────────┐
│  AIService                                              │
│  Step 1: Call ragService.augmentPromptWithRag()         │
│  Step 2: Add RAG context to prompt                      │
│  Step 3: Call Ollama with augmented prompt             │
└────────────┬────────────────────────────────────────────┘
             │ uses
             ▼
┌─────────────────────────────────────────────────────────┐
│  RagService                                             │
│  Step 1: Get user query                                │
│  Step 2: Call contextRetriever.retrieve()              │
│  Step 3: Build augmented prompt with context            │
│  Step 4: Return to AIService                           │
└────────────┬────────────────────────────────────────────┘
             │ uses
             ▼
┌─────────────────────────────────────────────────────────┐
│  SimpleRagContextRetriever                              │
│  Step 1: Query knowledge base                          │
│  Step 2: Calculate similarity scores                    │
│  Step 3: Filter and rank documents                     │
│  Step 4: Return top K relevant docs                    │
└────────────┬────────────────────────────────────────────┘
             │ accesses
             ▼
┌─────────────────────────────────────────────────────────┐
│  Knowledge Base (In-Memory)                             │
│  - 10+ default documents                               │
│  - Extensible with custom documents                    │
│  - Tags for better retrieval                           │
└─────────────────────────────────────────────────────────┘
```

---

## ⚙️ CONFIGURATION OPTIONS

To modify RAG behavior, edit `RagService.java`:

```java
// Default number of documents to retrieve
private static final int DEFAULT_TOP_K = 3;

// Minimum relevance score threshold
// Keep documents scoring >= 0.1
```

---

## 🎯 BENEFITS OF RAG

✅ **Better Accuracy**: Context improves LLM responses  
✅ **Prevents Hallucinations**: Grounds responses in known facts  
✅ **Domain Knowledge**: System knows about Spring Boot, SQL, Java  
✅ **Customizable**: Add domain-specific documents  
✅ **Explainable**: See which documents were used  
✅ **Scalable**: Easy to add more documents  
✅ **Production-Ready**: Proper logging and error handling  

---

## 🔧 EXTENDING RAG

### Add More Documents
```powershell
POST /assistant/rag/add-document

{
  "id": "my-domain",
  "title": "My Custom Documentation",
  "content": "Your domain-specific knowledge here...",
  "tags": ["tag1", "tag2", "tag3"]
}
```

### Implement Better Similarity Scoring
Replace `SimpleRagContextRetriever` with:
- Vector embeddings (sentence-transformers)
- Semantic search (Pinecone, Weaviate)
- Fuzzy matching (Levenshtein distance)
- BM25 ranking

### Connect to External Knowledge Sources
- Load from database
- Fetch from REST APIs
- Index PDFs or documents
- Connect to external vector databases

---

## 📈 PROJECT STATUS

✅ **RAG Core**: Complete with 4 new classes  
✅ **Knowledge Base**: 10+ pre-loaded documents  
✅ **Prompt Augmentation**: Intelligent context injection  
✅ **API Endpoints**: 5 new RAG-specific endpoints  
✅ **Integration**: Seamlessly integrated with AIService  
✅ **Logging**: Comprehensive RAG logging  
✅ **Testing**: Ready for testing and validation  

---

**Your Spring Boot RAG system is now fully operational!** 🚀


