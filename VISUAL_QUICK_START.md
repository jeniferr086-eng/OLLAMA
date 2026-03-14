# 📖 VISUAL QUICK START GUIDE

## 3-Step Setup (Copy & Paste)

### STEP 1️⃣ - Terminal 1

Copy this EXACTLY:
```powershell
ollama run phi
```

Paste into PowerShell and press Enter.

**What to expect:**
```
pulling phi...
[████████████████████] 100%
success
>>> send message (/? for help)
```

⏸️ **STOP HERE AND WAIT** → This terminal stays open!

---

### STEP 2️⃣ - Terminal 2

Open a NEW PowerShell window.

Copy this EXACTLY:
```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -jar target/spring-rag-assistant-1.0.0.jar
```

Paste and press Enter.

**What to expect:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___  '_  '_  '_ \/ _`  \ \ \ \
 \\/  ___) _)      (_   ) ) ) )
  '  ____ .___ __ _\__,  / / / /
 =========_==============___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

Started AiDevAssistantApplication v1.0.0
Tomcat initialized with port 8081
RAG: Initialized knowledge base with 11 documents
```

⏸️ **STOP HERE AND WAIT** → This terminal stays open too!

---

### STEP 3️⃣ - Terminal 3

Open ANOTHER new PowerShell window.

Copy this ENTIRE BLOCK:
```powershell
$code = '@GetMapping("/api/users")
public List<User> getUsers() {
    return userService.findAll();
}'

$body = @{ code = $code } | ConvertTo-Json

Write-Host "Sending request to AI..." -ForegroundColor Yellow
$start = Get-Date

$response = Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body `
    -TimeoutSec 120

$elapsed = ((Get-Date) - $start).TotalSeconds
Write-Host "`nResponse received in $([Math]::Round($elapsed, 1)) seconds:" -ForegroundColor Green
Write-Host "`n$($response.response)" -ForegroundColor Cyan
```

Paste and press Enter.

**What to expect:**
```
Sending request to AI...

Response received in 52.3 seconds:

This is a REST endpoint that retrieves a list of users from the database...
The @GetMapping annotation marks this as an HTTP GET handler...
[More explanation from Ollama with RAG context...]
```

✅ **SUCCESS!** You have a working AI assistant with RAG!

---

## Alternative: Use Web Interface

Instead of Terminal 3, you can use the web UI:

**Open in browser:**
```
http://localhost:8081/frontend.html
```

**You'll see:**
- Text box to paste code
- Button to "Explain API"
- See response below
- Much easier than PowerShell!

---

## What Each Terminal Does

| Terminal | Purpose | Keep Open? |
|----------|---------|-----------|
| 1 | Runs Ollama AI model | YES - Don't close! |
| 2 | Runs Spring Boot backend | YES - Don't close! |
| 3 | Send requests | NO - Can close after |

**Important:** Terminal 1 and 2 MUST stay open the whole time!

---

## How Long Will It Take?

### First Request
⏳ **45-60 seconds** - Ollama loads the model to GPU (this is normal!)

### Next Requests
⚡ **10-20 seconds** - Model is ready, just processing

### Time Breakdown (First Request)
- Ollama loading model: ~40 seconds
- Processing your request: ~10-20 seconds
- Network: ~1-2 seconds
- **Total: 45-60 seconds**

---

## If Something Goes Wrong

### "Cannot connect to Ollama"
❌ **Problem:** Terminal 1 isn't running  
✅ **Fix:** Check Terminal 1, should show `>>> send message`

### "Port 8081 in use"  
❌ **Problem:** Old Java process still running  
✅ **Fix:** 
```powershell
Get-Process java | Stop-Process -Force
```
Then restart Terminal 2

### "Timeout error"
❌ **Problem:** Taking longer than 120 seconds  
✅ **Fix:** Wait more - first request is slow! This is normal.

### Web page won't load
❌ **Problem:** Backend not running  
✅ **Fix:** Check Terminal 2 shows "Started AiDevAssistant"

---

## Keep These Terminals Open

DO NOT CLOSE Terminal 1 or 2!

```
Terminal 1: ollama run phi
├─ RUNNING
├─ Port: 11434
└─ KEEP OPEN ✓

Terminal 2: java -jar ...
├─ RUNNING
├─ Port: 8081
└─ KEEP OPEN ✓

Terminal 3: Your tests
├─ Run requests
├─ Can close
└─ Open again to test more
```

---

## Test Examples

### Test 1: Explain a Spring API
```powershell
$code = '@GetMapping("/users") public List<User> getAll() { return repo.findAll(); }'
$body = @{ code = $code } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" -Method Post -ContentType "application/json" -Body $body -TimeoutSec 120 | Select-Object response
```

### Test 2: Debug an Error
```powershell
$st = 'java.lang.NullPointerException at Service.java:42'
$body = @{ stacktrace = $st } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8081/assistant/debug" -Method Post -ContentType "application/json" -Body $body -TimeoutSec 120 | Select-Object response
```

### Test 3: Generate SQL
```powershell
$req = 'Get users from New York'
$body = @{ requirement = $req } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8081/assistant/sql" -Method Post -ContentType "application/json" -Body $body -TimeoutSec 120 | Select-Object response
```

---

## You Now Have

✅ Fully working AI assistant  
✅ RAG context included in responses  
✅ 11 documents in knowledge base  
✅ Can ask about: Spring Boot, SQL, Java, APIs, debugging  
✅ Both API and web UI  
✅ All fixes applied and verified  

---

## Save These Commands

Print this page or save to Notepad for next time!

```
Terminal 1: ollama run phi
Terminal 2: cd C:\Users\PC\IdeaProjects\untitled3 && java -jar target/spring-rag-assistant-1.0.0.jar
Terminal 3: [Use PowerShell script or open http://localhost:8081/frontend.html]
```

---

## You're Ready! 🚀

1. ✓ Open Terminal 1
2. ✓ Run `ollama run phi`
3. ✓ Open Terminal 2
4. ✓ Run `cd C:\Users\PC\IdeaProjects\untitled3 && java -jar target/spring-rag-assistant-1.0.0.jar`
5. ✓ Open Terminal 3
6. ✓ Run test or open web UI
7. ✓ Get AI explanations with RAG!

**All fixes are applied. System is ready. Just follow the 3 steps above!**

---

**Questions? See COMPLETE_SETUP_GUIDE.md for detailed help.**

