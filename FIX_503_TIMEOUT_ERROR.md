# 🔧 503 ERROR - TIMEOUT FIX

## 🔍 Root Cause Found

**Problem:** Spring Boot's default async request timeout is **30 seconds**, but Ollama takes **90-120 seconds** to respond.

**Result:** Backend times out the HTTP request before Ollama can respond → **503 Service Unavailable**

---

## ✅ Solution Applied

**Fixed Configuration Files:**

1. **application.yml** - Added:
   ```yaml
   server:
     servlet:
       async:
         request-timeout: 180000  # 180 seconds
   ```

2. **application.properties** - Added:
   ```properties
   spring.mvc.async.request-timeout=180000
   ```

---

## 🚀 Steps to Apply the Fix

### Step 1: Stop the Running Backend

```powershell
Get-Process java | Stop-Process -Force
```

### Step 2: Rebuild the Application

```powershell
cd C:\Users\PC\IdeaProjects\untitled3
mvn clean package -DskipTests
```

### Step 3: Start Ollama (if not running)

```powershell
# In a separate terminal
ollama serve
```

Wait until you see:
```
Listening on 127.0.0.1:11434
```

### Step 4: Start the Backend with the Fix

```powershell
java -Xmx3g -jar target/spring-rag-assistant-1.0.0.jar
```

Wait until you see:
```
Started AiDevAssistantApplication v1.0.0
Tomcat started on port 8081
```

### Step 5: Test the Fix

```powershell
$code = '@GetMapping("/api/users") public List<User> getUsers() { return userService.findAll(); }'
$body = @{ code = $code } | ConvertTo-Json

Write-Host "Testing with new timeout settings..." -ForegroundColor Yellow
$response = Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body `
    -TimeoutSec 120

Write-Host "✅ SUCCESS!" -ForegroundColor Green
Write-Host "`nResponse:`n$($response.response)" -ForegroundColor Cyan
```

---

## 📊 What Changed?

| Configuration | Before | After |
|--------------|--------|-------|
| Spring MVC Async Timeout | 30 sec (default) | **180 sec** |
| Ollama Client Timeout | 90 sec | 90 sec (no change) |
| WebClient Response Timeout | 120 sec | 120 sec (no change) |

Now the **Spring MVC async timeout (180s)** is longer than the **Ollama timeout (90s)**, so requests won't time out prematurely.

---

## ⚠️ Important Notes

- The **503 error** was NOT caused by Ollama being down
- The **503 error** was caused by **Spring Boot timing out too early**
- Ollama was responding, but taking 60-90 seconds
- Spring Boot's default 30-second timeout was killing the request before Ollama could finish

---

## 🎯 Expected Behavior Now

1. Request comes in → Backend forwards to Ollama
2. Ollama processes (takes 60-90 seconds)
3. **Spring Boot waits up to 180 seconds** (won't timeout at 30 seconds anymore)
4. Ollama responds → Backend forwards response to client
5. **✅ 200 OK** instead of 503 error

---

## 🔧 Quick Restart Script

Save this as `restart-backend.ps1`:

```powershell
Write-Host "🛑 Stopping Java backend..." -ForegroundColor Yellow
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

Write-Host "🔨 Rebuilding application..." -ForegroundColor Yellow
cd C:\Users\PC\IdeaProjects\untitled3
mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n✅ Build successful!" -ForegroundColor Green
    Write-Host "🚀 Starting backend with timeout fix..." -ForegroundColor Cyan
    java -Xmx3g -jar target/spring-rag-assistant-1.0.0.jar
} else {
    Write-Host "`n❌ Build failed!" -ForegroundColor Red
}
```

Then run:
```powershell
.\restart-backend.ps1
```

