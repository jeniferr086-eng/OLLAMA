package com.devassistant.controller;

import com.devassistant.dto.*;
import com.devassistant.rag.Document;
import com.devassistant.rag.RagService;
import com.devassistant.service.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/assistant")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class DevAssistantController {
    private final AIService aiService;
    private final RagService ragService;

    /**
     * Debug endpoint: Analyze stacktraces with RAG context
     */
    @PostMapping(value = "/debug", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<AIResponse> debug(@RequestBody StacktraceRequest req) {
        log.info("Debug endpoint called with stacktrace analysis request");
        String systemPrompt = "Analyze the following stacktrace. Return the root cause and a suggested fix. " +
                            "Consider the provided context when available.";
        return aiService.callOllama(req.getStacktrace(), systemPrompt)
                .map(AIResponse::new);
    }

    /**
     * SQL endpoint: Generate SQL queries with RAG context
     */
    @PostMapping(value = "/sql", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<AIResponse> sql(@RequestBody SqlRequest req) {
        log.info("SQL endpoint called for query generation");
        String systemPrompt = "Generate an optimized SQL query for the following requirement. " +
                            "Consider database best practices and the provided context.";
        return aiService.callOllama(req.getRequirement(), systemPrompt)
                .map(AIResponse::new);
    }

    /**
     * Explain API endpoint: Explain Spring Boot code with RAG context
     */
    @PostMapping(value = "/explain-api", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<AIResponse> explainApi(@RequestBody ExplainApiRequest req) {
        log.info("Explain API endpoint called for code analysis");
        String systemPrompt = "Explain the following Spring Boot API endpoint in detail. " +
                            "Include what it does, how it works, and best practices. " +
                            "Reference relevant context when available.";
        return aiService.callOllama(req.getCode(), systemPrompt)
                .map(AIResponse::new);
    }

    /**
     * RAG endpoint: View all documents in knowledge base
     */
    @GetMapping(value = "/rag/knowledge-base", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Document> getKnowledgeBase() {
        log.info("Knowledge base endpoint called");
        return ragService.getKnowledgeBase();
    }

    /**
     * RAG endpoint: Retrieve context for a query (for debugging/inspection)
     */
    @PostMapping(value = "/rag/retrieve", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Document> retrieveContext(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        log.info("RAG retrieve endpoint called with query: {}", query);
        return ragService.getKnowledgeBase().stream()
                .filter(doc -> doc.getContent().toLowerCase().contains(query.toLowerCase()) ||
                              doc.getTitle().toLowerCase().contains(query.toLowerCase()))
                .limit(5)
                .toList();
    }

    /**
     * RAG endpoint: Add custom document to knowledge base
     */
    @PostMapping(value = "/rag/add-document", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> addDocument(@RequestBody Map<String, Object> request) {
        String id = (String) request.get("id");
        String title = (String) request.get("title");
        String content = (String) request.get("content");
        @SuppressWarnings("unchecked")
        List<String> tags = (List<String>) request.get("tags");
        
        log.info("RAG add-document endpoint called with id: {}, title: {}", id, title);
        ragService.addCustomDocument(id, title, content, tags);
        
        return Map.of(
            "status", "success",
            "message", "Document added to knowledge base",
            "documentId", id,
            "documentTitle", title
        );
    }

    /**
     * RAG endpoint: Get augmented prompt (for debugging RAG)
     */
    @PostMapping(value = "/rag/augment-prompt", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> augmentPrompt(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        String systemPrompt = request.getOrDefault("systemPrompt", "You are a helpful assistant.");
        
        log.info("RAG augment-prompt endpoint called");
        String augmentedPrompt = ragService.augmentPromptWithRag(query, systemPrompt);
        
        return Map.of(
            "originalQuery", query,
            "systemPrompt", systemPrompt,
            "augmentedPrompt", augmentedPrompt
        );
    }
}
