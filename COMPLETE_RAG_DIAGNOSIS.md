# 🚨 RAG SYSTEM - COMPLETE TROUBLESHOOTING & ROOT CAUSE

## Issue Summary

**What's happening:**
- ✅ Backend is running on port 8081
- ✅ Ollama is running on port 11434
- ✅ RAG augmentation is working
- ❌ Ollama returns **503 Service Unavailable** after ~31 seconds

**Why this happens:**
Ollama is receiving the request but failing to process it or the model is crashing.

---

## Root Cause Analysis

### Theory #1: Model Memory Exhaustion
**Indicator:** 503 error after 30 seconds

**Why:** Even with RAG context limits (3KB), the phi model might be running out of memory:
- RAG adds ~2KB of context
- System prompt adds ~200 bytes
- User query adds variable amount
- Model inference tries to allocate memory → **Fails with 503**

**Solution:** Reduce prompt further OR use smaller model

### Theory #2: Ollama Process Crash
**Indicator:** 503 error consistently

**Why:** Ollama process becomes unresponsive and returns 503

**Solution:** Check Ollama logs, restart Ollama

### Theory #3: Model Not Properly Loaded
**Indicator:** First request fails

**Why:** `ollama run phi` doesn't guarantee phi is loaded, just starts it

**Solution:** Explicitly ensure model is loaded

---

## Immediate Diagnostic Steps

### 1. Check Ollama Response Directly

In PowerShell:
```powershell
$test = @{
    model = "phi"
    prompt = "Hello"
    stream = $false
} | ConvertTo-Json

try {
    $resp = Invoke-RestMethod -Uri "http://localhost:11434/api/generate" `
        -Method Post `
        -ContentType "application/json" `
        -Body $test `
        -TimeoutSec 60
    Write-Host "✅ Ollama responded: $($resp.response)"
} catch {
    Write-Host "❌ Ollama error: $($_.Exception.Message)"
}
```

If this also fails → **Ollama is broken**

### 2. Check Phi Model is Loaded

```powershell
Invoke-RestMethod -Uri "http://localhost:11434/api/tags" -TimeoutSec 10 | ConvertTo-Json
```

Should show phi in the list. If not:
```powershell
ollama pull phi
```

### 3. Check System Resources

```powershell
Get-Process | Where-Object { $_.Name -match "java|ollama" } | 
    Select-Object Name, @{Name="Memory";Expression={[math]::Round($_.WorkingSet/1GB,2)}}
```

Ollama using >4GB? **Memory issue**

### 4. Check Backend Logs

Look for error in console where backend is running:
```
ERROR in AIService or RagService
```

Should show exact error from Ollama.

---

## The RAG Flow (Where It Gets Stuck)

```
1. User sends: "@GetMapping code"
   ↓
2. Controller receives and calls AIService.callOllama(code, systemPrompt)
   ↓
3. AIService calls RagService.augmentPromptWithRag(code, systemPrompt)
   ├─ Retrieve similar docs from knowledge base
   ├─ Filter by relevance score >= 0.2
   ├─ Limit to 2 documents
   ├─ Truncate each to 500 chars
   ├─ Total prompt limited to 3000 chars
   └─ ✅ DONE quickly
   ↓
4. AIService gets augmented prompt (~2.5KB with context)
   ↓
5. AIService sends to Ollama: POST /api/generate
   {
     "model": "phi",
     "prompt": "[system prompt] + [2 docs] + [user code]",
     "stream": false
   }
   ↓
6. Ollama starts processing (should take 30-60 seconds)
   ↓
7. ❌ STUCK HERE - Ollama returns 503 error after ~31 seconds
```

**The 503 error at step 7 means:** Ollama started but failed to complete inference

---

## Why 503 After 31 Seconds?

**Pattern:** Error happens after consistent time (31 sec)

**Possible reasons:**
1. **Memory OOM** - Model allocated memory fully used
2. **Timeout** - Ollama timeout (not related to our 90-sec timeout)
3. **Process crash** - Ollama process terminates
4. **Resource limit** - System kills process due to resource limits

---

## Solutions to Try (In Order)

### Solution 1: Further Reduce RAG Context

Edit `RagService.java`, reduce limits:

```java
// Currently:
private static final int MAX_PROMPT_SIZE = 3000;
private static final int MAX_CONTENT_PER_DOC = 500;
private static final int DEFAULT_TOP_K = 2;

// Change to:
private static final int MAX_PROMPT_SIZE = 1500;      // 50% reduction
private static final int MAX_CONTENT_PER_DOC = 250;   // 50% reduction  
private static final int DEFAULT_TOP_K = 1;            // Only 1 doc
```

Rebuild and test.

### Solution 2: Use Smaller System Prompt

Edit `DevAssistantController.java`:

```java
// Current: ~200 chars
String systemPrompt = "Explain this code.";  // Much shorter

// Then rebuild and test
```

### Solution 3: Disable RAG Context

Test without any RAG at all:

```java
// In RagService.augmentPromptWithRag, temporarily change to:
return userQuery;  // Skip augmentation entirely
```

If this works, RAG context is the problem.

### Solution 4: Check Ollama Memory

Restart Ollama with explicit memory limits:

```powershell
$env:OLLAMA_NUM_GPU=0  # Use CPU only (no GPU)
ollama serve
```

Then test again.

### Solution 5: Try Bigger Model (if available)

```powershell
ollama list
```

If phi is having issues, try mistral or neural-chat (if available).

---

## The FIX I Applied

### ✅ Fixed: AIResponse Field Name

**Changed:** `private String result` → `private String response`

This ensures responses map to correct field. JAR has been rebuilt.

---

## Next Steps

1. **Verify the AIResponse fix took effect:**
   - Was JAR rebuilt? (Should be in target/)
   - Backend restarted with new JAR?

2. **Diagnose Ollama issue:**
   - Run direct test: `Invoke-RestMethod http://localhost:11434/api/generate`
   - Check if simple "Hello" works

3. **Apply Solution 1-5** as needed

4. **Check logs** in Ollama and Backend terminals for specific errors

---

## Expected Behavior After Fix

```
Request sent
     ↓
RAG retrieves and augments (2-3 seconds)
     ↓
Sent to Ollama
     ↓
Ollama processes (45-60 seconds)
     ↓
✅ Response returned with explanation
     ↓
Mapped to AIResponse.response field
     ↓
Returned to client
```

---

## Key Logs to Watch

**Ollama terminal:**
Look for errors like:
- `out of memory`
- `terminated`
- `error: ...`

**Backend terminal:**
Look for:
- `RAG: Starting augmentation for query`
- `RAG: Augmented prompt size: X characters`
- `AIService: Calling Ollama`
- `ERROR` messages

---

## Summary

**Fixed:**
- ✅ AIResponse field name mapping

**Diagnosed:**
- ❌ Ollama returning 503 after ~31 seconds
- Likely cause: Memory exhaustion during inference
- Or: Ollama process crashing

**To Fix:**
1. Try Solution 1 (reduce RAG context further)
2. Try Solution 4 (CPU-only mode)
3. Check Ollama terminal for error messages
4. Test Ollama directly with simple prompt

**Status:** Needs Ollama stability fix or resource reduction

---

**Last Updated:** March 13, 2026  
**Current Issue:** Ollama 503 error during inference

