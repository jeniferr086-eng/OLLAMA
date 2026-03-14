# 🔧 TROUBLESHOOTING GUIDE

## Error: HTTP 503 Service Unavailable

### 🔍 What This Means
The backend is running, but it cannot reach Ollama's `/api/generate` endpoint. The LLM service is unavailable.

### 🔧 Root Causes
1. **Ollama not running** - Service crashed or wasn't started
2. **Phi model not loaded** - Model is still loading or failed to load
3. **Model unresponsive** - Process is hung or stuck
4. **Port mismatch** - Ollama not on port 11434

### ✅ Quick Fixes

#### Solution 1: Restart Ollama (Usually Works!)
```powershell
# Kill Ollama
Stop-Process -Name ollama -Force -ErrorAction SilentlyContinue

# Wait
Start-Sleep -Seconds 3

# Restart with phi model
ollama run phi

# ⏳ WAIT 30-60 SECONDS for model to load
```

#### Solution 2: Check if Ollama is Running
```powershell
# Check if Ollama process exists
Get-Process | Where-Object { $_.Name -like "*ollama*" }

# Check if port 11434 is listening
netstat -ano | findstr :11434

# If nothing shows up, Ollama is not running
```

#### Solution 3: Verify Model Loaded
```powershell
# Test Ollama API directly
Invoke-RestMethod -Uri http://localhost:11434/api/generate `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"model":"phi","prompt":"test","stream":false}' `
  -TimeoutSec 30
```

If this works, Ollama is ready. If it times out or errors, restart Ollama.

---

## Error: Connection Refused to Ollama

### Root Cause
Ollama is not listening on port 11434.

### Fix
```powershell
# Make sure Ollama is started
ollama run phi

# Check if it's listening
netstat -ano | findstr :11434
```

---

## Error: Model Not Found

### Example
```
{"error":"model 'phi' not found"}
```

### Fix
```powershell
# Pull the model
ollama pull phi

# Then run it
ollama run phi
```

---

## Error: Backend Returns 503

### Debugging Steps

**Step 1: Check if backend is running**
```powershell
netstat -ano | findstr :8081
```
If nothing, restart backend:
```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -jar target/spring-rag-assistant-1.0.0.jar
```

**Step 2: Check if Ollama is running**
```powershell
netstat -ano | findstr :11434
```
If nothing, restart Ollama:
```powershell
ollama run phi
```

**Step 3: Test Ollama directly**
```powershell
Invoke-RestMethod -Uri http://localhost:11434/api/generate `
  -Method Post -ContentType "application/json" `
  -Body '{"model":"phi","prompt":"hi","stream":false}' `
  -TimeoutSec 60
```

**Step 4: Check Backend Logs**
Look at the console where backend is running for error messages.

---

## Performance Issues

### Problem: Responses are very slow

**Solution**: This is normal! 
- First request: 30-60 seconds (model loads to memory)
- Subsequent requests: 15-30 seconds (model already loaded)

### Problem: Timeout waiting for response

**Solution**: Increase timeout in frontend or wait longer
- Default timeout: 120 seconds
- If needed, edit `STARTUP_GUIDE.md` frontend timeout config

---

## Ollama Stuck/Hanging

### Symptoms
- Tests hang indefinitely
- No response after 2+ minutes
- Ollama process running but unresponsive

### Fix
```powershell
# Kill the process
Stop-Process -Name ollama -Force

# Wait
Start-Sleep -Seconds 5

# Restart
ollama run phi

# Monitor the startup (don't close the window!)
```

---

## Multiple Ollama Processes

### Problem
```powershell
Get-Process ollama
# Shows 2-3 ollama processes
```

### Fix
```powershell
# Kill all
Get-Process ollama | Stop-Process -Force

# Wait
Start-Sleep -Seconds 3

# Start fresh
ollama run phi
```

---

## Port Already in Use

### If Backend Port (8081) is in Use
```powershell
# Find what's using port 8081
netstat -ano | findstr :8081

# Kill the process (e.g., if PID is 12345)
Stop-Process -Id 12345 -Force

# Or kill all Java
Get-Process java | Stop-Process -Force

# Then restart backend
java -jar target/spring-rag-assistant-1.0.0.jar
```

### If Ollama Port (11434) is in Use
```powershell
# Find what's using port 11434
netstat -ano | findstr :11434

# Kill the process
Get-Process ollama | Stop-Process -Force

# Restart Ollama
ollama run phi
```

---

## Complete System Restart

When everything is broken:

```powershell
# 1. Kill everything
Get-Process java | Stop-Process -Force -ErrorAction SilentlyContinue
Get-Process ollama | Stop-Process -Force -ErrorAction SilentlyContinue

# 2. Wait
Start-Sleep -Seconds 3

# 3. Start Ollama (Terminal 1)
ollama run phi

# 4. Wait for model to load (60 seconds)
Start-Sleep -Seconds 60

# 5. Start Backend (Terminal 2)
cd C:\Users\PC\IdeaProjects\untitled3
java -jar target/spring-rag-assistant-1.0.0.jar

# 6. Open UI
http://localhost:8081/frontend.html
```

---

## System Health Check

Run this to verify everything is working:

```powershell
Write-Host "=== System Health Check ==="

# 1. Check Backend
$backend = netstat -ano | findstr :8081
if ($backend) { Write-Host "✓ Backend: Running on port 8081" } 
else { Write-Host "✗ Backend: NOT running" }

# 2. Check Ollama
$ollama = netstat -ano | findstr :11434
if ($ollama) { Write-Host "✓ Ollama: Running on port 11434" }
else { Write-Host "✗ Ollama: NOT running" }

# 3. Check Frontend
$frontend = Invoke-WebRequest http://localhost:8081/frontend.html -UseBasicParsing -ErrorAction SilentlyContinue
if ($frontend.StatusCode -eq 200) { Write-Host "✓ Frontend: Accessible (200 OK)" }
else { Write-Host "✗ Frontend: Not accessible" }

Write-Host "=== End Check ==="
```

---

## Contact & Support

For more help:
- Check `STARTUP_GUIDE.md` - How to start the system
- Check `RAG_IMPLEMENTATION.md` - RAG details
- Check logs in the terminal where backend is running
- Review `application.properties` for configuration

---

**Remember**: 
- Both Ollama AND Backend must be running
- Ollama needs 30-60 seconds to load the model
- 503 errors = Ollama not responding
- Restart with: `ollama run phi` in one terminal and `java -jar target/spring-rag-assistant-1.0.0.jar` in another


