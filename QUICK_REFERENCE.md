# 🎯 QUICK REFERENCE - RAG SYSTEM

## 🚀 START HERE (Do These 3 Steps)

### Terminal 1
```powershell
ollama run phi
```
Wait for: `success` ✓

### Terminal 2
```powershell
cd C:\Users\PC\IdeaProjects\untitled3
java -jar target/spring-rag-assistant-1.0.0.jar
```
Wait for: `Started AiDevAssistant` ✓

### Terminal 3
```powershell
$code = '@GetMapping("/api/users") public List<User> getUsers() { return userService.findAll(); }'
$body = @{ code = $code } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8081/assistant/explain-api" -Method Post -ContentType "application/json" -Body $body -TimeoutSec 120 | Select-Object response
```

---

## 📊 Expected Results

**First time:** ⏳ 45-60 sec (Ollama loading model)  
**Next times:** ⏳ 10-20 sec (model cached)  
**Response:** ✅ AI explanation with RAG context

---

## 🔗 Endpoints

```
explain-api   → Explain code
debug         → Debug errors
sql           → Generate SQL
knowledge-base → View documents
retrieve      → Search documents  
add-document  → Add custom doc
```

All at: `http://localhost:8081/assistant/{endpoint}`

---

## 🌐 Web UI

```
http://localhost:8081/frontend.html
```

---

## ❌ Common Issues

| Error | Fix |
|-------|-----|
| "Cannot connect" | Run Terminal 1 |
| "Port in use" | `Get-Process java \| Stop-Process -Force` |
| "Timeout" | Restart Ollama |
| "404" | Check backend running |

---

## 📁 Files Changed

- `RagService.java` - Context limits
- `AIService.java` - Error messages
- `WebClientConfig.java` - Timeouts

---

## ✅ What's Fixed

✅ No 500 errors  
✅ Clear error messages  
✅ No hanging requests  
✅ Proper context size  

---

## 💡 Tips

- First request is slow (model loading) - normal!
- Keep all 3 terminals open
- Browser F12 shows errors
- Check terminal logs for issues

---

**Ready? Start with: `ollama run phi`** 🚀

