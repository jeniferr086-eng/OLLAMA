# ✅ Running the System - Step by Step

## Prerequisites Check
- [ ] Java 17+ installed: `java -version`
- [ ] Ollama installed: `ollama --version`
- [ ] Spring Boot JAR built: `target/spring-rag-assistant-1.0.0.jar` exists
- [ ] Port 8081 and 11434 not in use

## Step 1: Kill Any Previous Processes

Run in PowerShell:
```powershell
Get-Process java,ollama | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 3
Write-Host "Previous processes killed"
```

Expected: No errors, processes terminated

## Step 2: Start Ollama (Terminal 1)

```powershell
ollama run phi
```

Expected output:
```
pulling phi...
success
>>> send message (/? for help)
```

⏳ **Wait 30-60 seconds for model to fully load**

⚠️ **DO NOT CLOSE THIS TERMINAL** - Ollama must stay running

## Step 3: Start Backend (Terminal 2)

```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -jar target/spring-rag-assistant-1.0.0.jar
```

Expected output (look for these lines):
```
Started AiDevAssistantApplication
Tomcat initialized with port 8081
RAG: Added document 'Spring Boot Basics'
RAG: Added document 'Spring WebFlux'
...
RAG: Initialized knowledge base with 11 documents
```

⏳ **Takes about 10-15 seconds to fully start**

⚠️ **DO NOT CLOSE THIS TERMINAL** - Backend must stay running

## Step 4: Verify System is Ready (Terminal 3)

```powershell
# Check Ollama is listening
Write-Host "Checking Ollama..."
netstat -ano | findstr :11434
# Should show something like: TCP    127.0.0.1:11434    0.0.0.0:0    LISTENING

# Check Backend is listening  
Write-Host "Checking Backend..."
netstat -ano | findstr :8081
# Should show something like: TCP    127.0.0.1:8081     0.0.0.0:0    LISTENING
```

Expected: Both ports showing LISTENING status

## Step 5: Test the API (Terminal 3)

```powershell
Write-Host "Testing /assistant/explain-api..." -ForegroundColor Yellow

$code = '@GetMapping("/api/users")
public List<User> getUsers() {
    return userService.findAll();
}'

$body = @{ code = $code } | ConvertTo-Json

Write-Host "Sending request (this will take 30-60 seconds)..." -ForegroundColor Cyan

$response = Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body `
    -TimeoutSec 120

Write-Host "`n✅ SUCCESS! Response received:" -ForegroundColor Green
Write-Host $response.response -ForegroundColor Cyan
```

Expected:
- ⏳ First request: Wait 30-60 seconds (Ollama inference)
- ✅ Response: Detailed explanation of the Spring Boot endpoint with RAG context

## Step 6: Subsequent Tests (Much Faster!)

```powershell
$code = '@PostMapping("/users")
public ResponseEntity<User> createUser(@RequestBody User user) {
    return ResponseEntity.ok(userService.save(user));
}'

$body = @{ code = $code } | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body `
    -TimeoutSec 60

Write-Host $response.response
```

Expected: 10-20 seconds (model already loaded in memory)

## Common Issues While Running

### Issue: "Cannot connect to Ollama (connection refused)"
```
❌ Means: Ollama is not running
✅ Fix: Make sure Terminal 1 shows ">>> send message"
✅ Fix: Run: ollama run phi
```

### Issue: "Ollama timeout (90 seconds)"
```
❌ Means: Ollama didn't respond in time
✅ Fix: Restart Ollama (stop and `ollama run phi`)
✅ Fix: System might be slow, try again
```

### Issue: "Port 8081 already in use"
```
❌ Means: Another process using that port
✅ Fix: Kill Java: Get-Process java | Stop-Process -Force
✅ Fix: Wait 2 seconds and restart backend
```

### Issue: "Port 11434 already in use"
```
❌ Means: Another Ollama process running
✅ Fix: Kill Ollama: Get-Process ollama | Stop-Process -Force
✅ Fix: Wait 3 seconds and restart: ollama run phi
```

### Issue: Backend won't start at all
```
❌ Check: Look at console output for specific error
✅ Try: Kill all Java: Get-Process java | Stop-Process -Force
✅ Try: Clean rebuild: mvn clean package -DskipTests
✅ Try: Restart: java -jar target/spring-rag-assistant-1.0.0.jar
```

## Performance Notes

### First Request (Cold Start)
- Time: 45-60 seconds
- Why: Ollama model loading to GPU + inference
- Normal? YES ✓ This is expected

### Subsequent Requests  
- Time: 10-20 seconds
- Why: Model already loaded + just inference
- Faster? YES ✓ Much better

### Request Timeout
- If waiting >120 seconds → Something went wrong
- Check: Is Ollama responding? (check Terminal 1)
- Restart: Stop and `ollama run phi`

## Terminal Layout (Recommended)

```
Your Screen (e.g., 1920x1080):

┌─────────────────┬─────────────────┐
│                 │                 │
│   Terminal 1    │   Terminal 2    │
│   (Ollama)      │   (Backend)     │
│                 │                 │
│ ollama run phi  │ java -jar ...   │
│                 │                 │
│ >>> send msg    │ Started Assist  │
│                 │ RAG: 11 docs    │
│                 │                 │
└─────────────────┴─────────────────┘
           
┌──────────────────────────────────┐
│         Terminal 3               │
│       (Testing/Requests)         │
│                                  │
│ $response = Invoke-RestMethod... │
│ $response.response               │
│                                  │
└──────────────────────────────────┘
```

## Useful Commands Cheat Sheet

```powershell
# View Ollama logs (Terminal 1)
# They appear in real-time as requests come in

# View Backend logs (Terminal 2)
# Look for: "AIService: Calling Ollama"
# Look for: "RAG: Starting augmentation"

# Check if services running
netstat -ano | findstr ":8081\|:11434"

# Kill everything and start over
Get-Process java,ollama | Stop-Process -Force
Start-Sleep -Seconds 3
# Then restart both terminals

# Watch system resources while running
Get-Process java | Select-Object WorkingSet
# Should see ~1-2GB for java process

# Check backend health
Invoke-RestMethod http://localhost:8081/actuator -UseBasicParsing

# Test Ollama directly
Invoke-RestMethod -Uri http://localhost:11434/api/generate `
  -Method Post -ContentType "application/json" `
  -Body '{"model":"phi","prompt":"test","stream":false}' `
  -TimeoutSec 30
```

## Success Indicators

✅ Terminal 1: Shows ">>> send message" (Ollama ready)  
✅ Terminal 2: Shows "Started AiDevAssistant" (Backend ready)  
✅ Terminal 3: Requests get responses (API working)  
✅ Response: Contains explanation of your code (RAG working)  

## Next: Web Frontend (Optional)

Once API is working, you can open the web UI:
```
http://localhost:8081/frontend.html
```

This provides a nice interface for testing without PowerShell.

---

## Still Having Issues?

1. **Check** `TROUBLESHOOTING.md` for more detailed debugging
2. **Review** `RAG_QUICKSTART.md` for quick reference
3. **Read** `RAG_FIXES_APPLIED.md` for technical details

---

**You've got this! Follow the steps above and you'll be running the RAG system successfully. 🚀**

