# ⚠️ 503 ERROR SOLUTION - Fix Now

## Problem Analysis

You're getting **503 Service Unavailable** error. This means:
- ✅ Backend is running
- ❌ Backend can't connect to Ollama OR Ollama crashed
- ❌ Ollama response is timing out

---

## Solution: Restart Everything Fresh

### STEP 1: Kill All Processes

Open **New PowerShell as Administrator** and run:

```powershell
Get-Process java | Stop-Process -Force -ErrorAction SilentlyContinue
Get-Process ollama | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 5
Write-Host "All processes killed" -ForegroundColor Green
```

---

### STEP 2: Start Ollama Fresh

Open **Terminal 1** and run:

```powershell
ollama serve
```

**What to expect:**
```
time=2026-03-13T16:45:00.000Z level=info msg="Listening on 127.0.0.1:11434"
```

⏸️ **WAIT** until you see this message before proceeding!

---

### STEP 3: Start Backend Fresh

Open **Terminal 2** and run:

```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -Xmx3g -jar target/spring-rag-assistant-1.0.0.jar
```

**What to expect:**
```
Started AiDevAssistantApplication v1.0.0
Tomcat initialized with port 8081
RAG: Initialized knowledge base with 11 documents
```

⏸️ **WAIT** until you see these messages!

---

### STEP 4: Test API

Open **Terminal 3** and run:

```powershell
$code = '@GetMapping("/api/users") public List<User> getUsers() { return userService.findAll(); }'
$body = @{ code = $code } | ConvertTo-Json

Write-Host "Sending request..." -ForegroundColor Yellow
$start = Get-Date

$response = Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body `
    -TimeoutSec 120

$elapsed = ((Get-Date) - $start).TotalSeconds
Write-Host "`n✅ SUCCESS in $elapsed seconds!" -ForegroundColor Green
Write-Host "`nResponse:`n$($response.response)" -ForegroundColor Cyan
```

---

## If Still Getting 503

The issue is Ollama is not responding. Try these fixes:

### Fix 1: Restart Ollama
In Terminal 1, press **Ctrl+C** and run again:
```powershell
ollama serve
```

### Fix 2: Check Ollama is Responding
In Terminal 3, test Ollama directly:
```powershell
Invoke-RestMethod -Uri "http://localhost:11434/api/tags" -TimeoutSec 10
```

Should return list of models. If error, Ollama crashed.

### Fix 3: Clear Ollama Cache
```powershell
Remove-Item -Path "$env:USERPROFILE\.ollama" -Recurse -Force
ollama serve
```

Then try again.

### Fix 4: Use Different Port
If port 11434 is stuck:
```powershell
$proc = (netstat -ano | findstr ":11434" | Select-Object -First 1 | Split-String)[4]
taskkill /F /PID $proc
Start-Sleep -Seconds 3
ollama serve
```

---

## Alternative: Use Mock Backend

If Ollama keeps crashing, use mock backend (no Ollama needed):

```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -jar target/spring-rag-assistant-1.0.0.jar --spring.profiles.active=mockbackend
```

Then in Terminal 3:
```powershell
$code = '@GetMapping("/api/users") public List<User> getUsers() { return userService.findAll(); }'
$body = @{ code = $code } | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8082/assistant/explain-api" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body `
    -TimeoutSec 30

Write-Host $response.result
```

**Note:** Port is 8082 for mock, 8081 for production.

---

## System Requirements

Make sure your system has:
- ✅ 8GB+ RAM available (Ollama needs memory)
- ✅ 10GB+ disk space (for models)
- ✅ Stable network connection
- ✅ No firewall blocking ports 11434 or 8081

---

## Debugging Commands

If still stuck, try these:

```powershell
# Check ports
netstat -ano | findstr "11434\|8081"

# Check processes
Get-Process java, ollama

# Check Ollama health
curl -s http://localhost:11434/api/tags

# Check logs
Get-Content "C:\Users\PC\IdeaProjects\untitled3\backend.log" -Tail 100

# Kill specific PID
taskkill /F /PID [PID_NUMBER]
```

---

## Summary

**503 error = Ollama not responding**

1. Kill all processes
2. Start Ollama in Terminal 1
3. Start Backend in Terminal 2
4. Test in Terminal 3

**If still fails:**
- Use mock backend with `--spring.profiles.active=mockbackend`
- Check ports are not stuck: `netstat -ano | findstr "11434\|8081"`
- Ensure system has 8GB+ RAM available

---

**Follow these steps exactly. You should get a working response!**

