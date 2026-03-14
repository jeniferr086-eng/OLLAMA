# 🚀 HOW TO RESTART SERVICES

## ✅ All Services Stopped

Your services have been stopped. Here's how to restart them when you need them:

---

## 🔄 Quick Restart Commands

### **Option 1: Start Both Services (Recommended)**

**Terminal 1 - Start Ollama:**
```powershell
ollama serve
```

**Terminal 2 - Start Backend (after Ollama is running):**
```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -Xmx3g -jar target/spring-rag-assistant-1.0.0.jar
```

---

### **Option 2: One-Line Restart (Background)**

```powershell
# Start Ollama in background
Start-Process powershell -ArgumentList "-NoExit", "-Command", "ollama serve"

# Wait for Ollama to start
Start-Sleep -Seconds 5

# Start Backend in background
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd C:\Users\PC\IdeaProjects\untitled3; java -Xmx3g -jar target/spring-rag-assistant-1.0.0.jar"

Write-Host "✅ Services starting in background windows..." -ForegroundColor Green
Write-Host "⏳ Wait 15-20 seconds for startup" -ForegroundColor Yellow
Write-Host "🌐 Then open: http://localhost:8081/frontend.html" -ForegroundColor Cyan
```

---

### **Option 3: Full Restart Script**

Save this as `restart-services.ps1`:

```powershell
Write-Host "🚀 RESTARTING ALL SERVICES..." -ForegroundColor Cyan

# Stop any existing services
Write-Host "Stopping old processes..." -ForegroundColor Yellow
Get-Process java,ollama -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

# Start Ollama
Write-Host "`nStarting Ollama..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "ollama serve"
Start-Sleep -Seconds 5

# Start Backend
Write-Host "Starting Backend..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd C:\Users\PC\IdeaProjects\untitled3; java -Xmx3g -jar target/spring-rag-assistant-1.0.0.jar"

# Wait and check
Write-Host "`n⏳ Waiting for services to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

try {
    $health = Invoke-RestMethod -Uri "http://localhost:8081/actuator/health" -TimeoutSec 5
    Write-Host "✅ Backend is UP! Status: $($health.status)" -ForegroundColor Green
    Write-Host "🌐 Open: http://localhost:8081/frontend.html" -ForegroundColor Cyan
} catch {
    Write-Host "⏳ Backend still starting... check in 10 seconds" -ForegroundColor Yellow
}
```

Then run:
```powershell
.\restart-services.ps1
```

---

## 📋 Step-by-Step Manual Restart

### **Step 1: Start Ollama**

Open PowerShell and run:
```powershell
ollama serve
```

Wait for this message:
```
Listening on 127.0.0.1:11434
```

**Keep this terminal open!**

---

### **Step 2: Start Backend**

Open a **new** PowerShell window and run:
```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -Xmx3g -jar target/spring-rag-assistant-1.0.0.jar
```

Wait for these messages:
```
Started AiDevAssistantApplication v1.0.0
Tomcat started on port 8081
RAG: Initialized knowledge base with 11 documents
```

**Keep this terminal open too!**

---

### **Step 3: Verify Services**

Open a **third** PowerShell window and run:
```powershell
# Check backend
Invoke-RestMethod -Uri "http://localhost:8081/actuator/health"

# Should show: status : UP
```

---

### **Step 4: Open Frontend**

Open browser and go to:
```
http://localhost:8081/frontend.html
```

**You're ready to use the AI assistant!** 🎉

---

## ⚡ Quick Commands Reference

### **Check if Services are Running:**
```powershell
Get-Process java,ollama -ErrorAction SilentlyContinue | Select-Object ProcessName, Id, StartTime
```

### **Stop All Services:**
```powershell
Get-Process java,ollama -ErrorAction SilentlyContinue | Stop-Process -Force
```

### **Check Backend Health:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/actuator/health"
```

### **Check Ollama:**
```powershell
Invoke-RestMethod -Uri "http://localhost:11434/api/tags"
```

---

## 🔧 If You Need to Rebuild First

If you made code changes, rebuild before restarting:

```powershell
# Stop services
Get-Process java,ollama -ErrorAction SilentlyContinue | Stop-Process -Force

# Rebuild
cd C:\Users\PC\IdeaProjects\untitled3
mvn clean package -DskipTests

# Then follow restart steps above
```

---

## 📊 Startup Time Expectations

| Service | Startup Time | Ready When |
|---------|-------------|------------|
| **Ollama** | 3-5 seconds | "Listening on 127.0.0.1:11434" |
| **Backend** | 10-15 seconds | "Started AiDevAssistantApplication" |
| **First Request** | 60-180 seconds | Model loads into memory |

---

## ❓ Troubleshooting

### **Backend won't start - Port 8081 in use:**
```powershell
# Find what's using port 8081
Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue

# Kill it
Get-Process -Id <PID> | Stop-Process -Force
```

### **Ollama won't start - Port 11434 in use:**
```powershell
# Find what's using port 11434
Get-NetTCPConnection -LocalPort 11434 -ErrorAction SilentlyContinue

# Kill it
Get-Process -Id <PID> | Stop-Process -Force
```

### **Backend starts but can't connect to Ollama:**
Make sure Ollama is running **before** starting the backend!

---

## 💾 Save for Later

**Create a desktop shortcut:**

1. Right-click desktop → New → Shortcut
2. Location: 
   ```
   powershell.exe -File "C:\Users\PC\IdeaProjects\untitled3\restart-services.ps1"
   ```
3. Name it: "Start AI Assistant"
4. Double-click to start services anytime!

---

## 🎯 Remember

**Always start in this order:**
1. ✅ Ollama first
2. ✅ Backend second (after Ollama is ready)
3. ✅ Open frontend third

**Never start backend before Ollama is ready!**

---

**Services are currently stopped. Use any method above to restart when needed!** 🚀

