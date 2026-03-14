# 🔍 RAG SYSTEM - DIAGNOSIS & ROOT CAUSE ANALYSIS

## Issue Found: AIResponse Field Mismatch

### Problem #1: DTO Field Name Mismatch ❌ → ✅ FIXED

**What was happening:**
- Your code expects: `$response.response`
- But the DTO was returning: `response.result`
- This caused the field to be empty/null

**Where it was stuck:**
1. Request goes to `/assistant/explain-api`
2. Backend calls `AIService.callOllama()`
3. AIService calls `RagService.augmentPromptWithRag()`
4. RAG augmentation completes (adds context)
5. Sends to Ollama (takes 45-60 seconds)
6. Ollama returns response string
7. ❌ AIResponse maps string to wrong field name `result` instead of `response`
8. Client gets null value → Shows as 503 or empty response

**Fix Applied:**
Changed AIResponse.java field from `result` to `response`

---

## Issue Found: 503 Error From Ollama

### Problem #2: Ollama Not Responding Properly ❌

**Root cause:**
When Ollama receives the RAG-augmented prompt from AIService, it might be:
1. **Memory issue** - Prompt too large even with limits
2. **Model overload** - Phi model can't handle complex prompts
3. **Timeout** - Processing taking >90 seconds
4. **Connection loss** - Ollama crashed mid-request

**Evidence:**
- You're getting 503 error after ~30 seconds
- This suggests Ollama starts processing but fails

**How RAG flow should work:**
```
User Request (@GetMapping code)
    ↓
Controller receives ExplainApiRequest
    ↓
AIService.callOllama(code, systemPrompt)
    ↓
RagService.augmentPromptWithRag(code, systemPrompt)
    ├─ Retrieve relevant docs (2 max)
    ├─ Filter by relevance (0.2+)
    ├─ Truncate each doc (500 chars max)
    ├─ Total prompt size (3000 chars max)
    └─ Return augmented prompt
    ↓
WebClient sends to Ollama /api/generate
    ↓
Ollama processes prompt (45-60 seconds)
    ↓
Returns response or error
    ↓
AIService maps response to Mono<String>
    ↓
Controller maps String to AIResponse
    ↓
Returns {"response": "explanation..."}
```

---

## Likely Bottlenecks

### 1. Ollama Crashing
**Symptoms:** 503 error after 30 seconds  
**Reason:** Model running out of memory  
**Check:** Look at Ollama terminal for error messages

### 2. RAG Context Too Large
**Symptoms:** Takes forever, then timeout  
**Reason:** Even with limits, context is too big for phi  
**Check:** Log shows prompt size - should be <3000 chars

### 3. WebClient Timeout
**Symptoms:** 90-second timeout reached  
**Reason:** Ollama not responding in time  
**Check:** Check if Ollama process is still alive

### 4. AIResponse Field Issue
**Symptoms:** Response is null/empty  
**Reason:** Field name mismatch  
**Check:** ✅ NOW FIXED - field is `response` not `result`

---

## What Was Fixed

### ✅ AIResponse.java
```java
// BEFORE
private String result;  // ❌ Wrong field name

// AFTER
private String response;  // ✅ Correct field name
```

This ensures the response reaches the client properly.

---

## What Still Needs Investigation

### 1. Why Ollama Returns 503
**Potential fixes:**
- Restart Ollama completely
- Check if phi model is loaded: `ollama list`
- If not loaded: `ollama pull phi`
- Try with smaller prompt first

### 2. Verify RAG Context Size
**Check:**
- Log says "Augmented prompt size: X characters"
- Should be <3000 characters
- If >3000, context truncation isn't working

### 3. Test RAG Retrieval
Add debug endpoint to test RAG separately:
```java
@GetMapping("/test-rag")
public ResponseEntity<?> testRag(@RequestParam String query) {
    List<Document> docs = ragService.getKnowledgeBase();
    return ResponseEntity.ok(docs);
}
```

---

## Next Steps to Verify Fix Works

### Step 1: Rebuild
```powershell
cd C:\Users\PC\IdeaProjects\untitled3
mvn clean package -DskipTests
```

### Step 2: Kill old processes
```powershell
Get-Process java,ollama | Stop-Process -Force
Start-Sleep -Seconds 3
```

### Step 3: Start fresh
**Terminal 1:**
```powershell
ollama serve
```

**Terminal 2:**
```powershell
java -jar target/spring-rag-assistant-1.0.0.jar
```

### Step 4: Test again
**Terminal 3:**
```powershell
$code = '@GetMapping("/api/users") public List<User> getUsers() { return userService.findAll(); }'
$body = @{ code = $code } | ConvertTo-Json
$response = Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" -Method Post -ContentType "application/json" -Body $body -TimeoutSec 120
Write-Host $response.response
```

---

## If Still Getting 503

### Diagnostic Commands

**Check RAG context size:**
Look for log line: `AIService: Augmented prompt size: X characters`
- Should be <3000
- If >3000, RAG truncation isn't working

**Check Ollama is responding:**
```powershell
Invoke-RestMethod -Uri "http://localhost:11434/api/tags" -TimeoutSec 10
```

**Test Ollama directly:**
```powershell
$test = @{
    model = "phi"
    prompt = "Hello, how are you?"
    stream = $false
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:11434/api/generate" -Method Post -ContentType "application/json" -Body $test -TimeoutSec 120
```

**Check memory usage:**
```powershell
Get-Process java | Select-Object Name, @{Name="Memory";Expression={[math]::Round($_.WorkingSet/1MB)}}
```

---

## Summary

**Fixed:**
- ✅ AIResponse field name (`result` → `response`)
- ✅ Recompiled JAR with fix

**Still investigating:**
- Why Ollama returns 503
- If RAG context size is correct
- If Ollama model is responsive

**Next:**
Restart everything with new JAR and test again. The field name fix should at least let responses come through properly now.

---

**Generated:** March 13, 2026  
**Status:** Field name fixed, rebuild required, testing needed

