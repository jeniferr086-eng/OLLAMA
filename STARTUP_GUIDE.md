# 🚀 HOW TO RUN SPRING RAG ASSISTANT

## Quick Start Command

**Use the CORRECT JAR filename:**

```powershell
# Terminal 1: Start Ollama
ollama run phi

# Terminal 2: Start Backend
cd C:\Users\PC\IdeaProjects\untitled3
java -jar target/spring-rag-assistant-1.0.0.jar

# Browser: Open UI
http://localhost:8081/frontend.html
```

---

## ⚠️ IMPORTANT - JAR File Name

**OLD (WRONG)**: `ai-dev-assistant-1.0.0.jar` ❌

**NEW (CORRECT)**: `spring-rag-assistant-1.0.0.jar` ✅

---

## Why The Name Changed?

The project was renamed from `untitled3` to `spring-rag-assistant` in the `pom.xml`:

```xml
<artifactId>spring-rag-assistant</artifactId>
<name>Spring RAG Assistant</name>
```

This generated a new JAR with the updated name.

---

## Complete Startup Script

Save this as `start-backend.ps1`:

```powershell
# Stop any running Java processes
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force

# Wait a moment
Start-Sleep -Seconds 2

# Navigate to project
cd C:\Users\PC\IdeaProjects\untitled3

# Start backend with CORRECT JAR name
java -jar target/spring-rag-assistant-1.0.0.jar
```

Run it:
```powershell
.\start-backend.ps1
```

---

## Verify It's Running

Check if port 8081 is listening:
```powershell
netstat -ano | findstr :8081
```

Test the frontend:
```powershell
Invoke-WebRequest http://localhost:8081/frontend.html
```

---

## System Requirements

1. **Java 17+** - To run the JAR
2. **Ollama** - LLM server running on port 11434
3. **Browser** - To access the UI

---

## All Available Commands

```powershell
# Build the project
mvn clean package -DskipTests

# Run tests
mvn test

# Run with default profile
java -jar target/spring-rag-assistant-1.0.0.jar

# Check what's in target directory
dir target/*.jar

# Kill any running backend
Get-Process java | Stop-Process -Force
```

---

**Remember: Use `spring-rag-assistant-1.0.0.jar` not `ai-dev-assistant-1.0.0.jar`** ✅


