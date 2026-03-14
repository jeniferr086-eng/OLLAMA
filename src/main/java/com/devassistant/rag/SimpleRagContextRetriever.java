package com.devassistant.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Simple RAG context retriever using TF-IDF-like similarity scoring
 */
@Slf4j
@Component
public class SimpleRagContextRetriever implements RagContextRetriever {
    
    private List<Document> knowledgeBase = new ArrayList<>();
    
    public SimpleRagContextRetriever() {
        initializeDefaultDocuments();
    }
    
    @Override
    public List<Document> retrieve(String query, int topK) {
        log.info("RAG Retrieval: Searching for context relevant to query");
        
        // Calculate similarity scores for all documents
        knowledgeBase.forEach(doc -> {
            double score = calculateSimilarity(query, doc);
            doc.setRelevanceScore(score);
        });
        
        // Sort by relevance score and return top K
        List<Document> retrieved = knowledgeBase.stream()
            .filter(doc -> doc.getRelevanceScore() > 0.0)
            .sorted((a, b) -> Double.compare(b.getRelevanceScore(), a.getRelevanceScore()))
            .limit(topK)
            .collect(Collectors.toList());
        
        log.info("RAG: Retrieved {} relevant documents", retrieved.size());
        retrieved.forEach(doc -> log.debug("RAG: Doc '{}' with score {}", doc.getTitle(), doc.getRelevanceScore()));
        
        return retrieved;
    }
    
    @Override
    public void addDocument(Document doc) {
        knowledgeBase.add(doc);
        log.info("RAG: Added document '{}' to knowledge base", doc.getTitle());
    }
    
    @Override
    public List<Document> getAllDocuments() {
        return new ArrayList<>(knowledgeBase);
    }
    
    @Override
    public void initializeDefaultDocuments() {
        // Initialize with comprehensive Spring Boot and Java knowledge base
        
        // Spring Boot knowledge
        addDocument(new Document(
            "spring-1",
            "Spring Boot Basics",
            "Spring Boot is an opinionated framework for building Spring applications. " +
            "It simplifies setup and development by providing auto-configuration and embedded servers. " +
            "Key features: auto-configuration, embedded containers, production-ready.",
            Arrays.asList("spring-boot", "framework", "java")
        ));
        
        addDocument(new Document(
            "spring-2",
            "Spring WebFlux",
            "Spring WebFlux provides reactive programming support for Spring. " +
            "It uses non-blocking I/O and handles concurrent requests efficiently. " +
            "Built on Project Reactor for functional reactive API.",
            Arrays.asList("spring-webflux", "reactive", "async", "non-blocking")
        ));
        
        addDocument(new Document(
            "spring-3",
            "Spring Web Controllers",
            "@RestController annotation marks a class as a REST endpoint. " +
            "@GetMapping, @PostMapping, @PutMapping handle HTTP methods. " +
            "@RequestBody binds request body to method parameter. CrossOrigin enables CORS.",
            Arrays.asList("spring-mvc", "rest", "controller", "endpoints")
        ));
        
        // Database knowledge
        addDocument(new Document(
            "db-1",
            "SQL Basics",
            "SQL is used to query and manipulate relational databases. " +
            "SELECT retrieves data, INSERT adds data, UPDATE modifies, DELETE removes. " +
            "WHERE clause filters results, JOIN combines tables.",
            Arrays.asList("sql", "database", "query", "relational")
        ));
        
        addDocument(new Document(
            "db-2",
            "Advanced SQL Queries",
            "Use JOINs to combine multiple tables: INNER JOIN, LEFT JOIN, RIGHT JOIN. " +
            "GROUP BY aggregates data, HAVING filters groups. " +
            "Subqueries and CTEs for complex data retrieval.",
            Arrays.asList("sql", "advanced", "joins", "aggregation")
        ));
        
        // Java knowledge
        addDocument(new Document(
            "java-1",
            "Java Exception Handling",
            "Try-catch blocks handle exceptions. Checked exceptions must be caught. " +
            "Finally block executes regardless of exception. " +
            "NullPointerException occurs when accessing null object. Use null checks.",
            Arrays.asList("java", "exceptions", "error-handling", "debugging")
        ));
        
        addDocument(new Document(
            "java-2",
            "Java Collections and Streams",
            "List, Set, Map are core collections. " +
            "Stream API provides functional operations: map, filter, reduce. " +
            "Lambda expressions simplify functional programming.",
            Arrays.asList("java", "collections", "streams", "functional")
        ));
        
        // API Design knowledge
        addDocument(new Document(
            "api-1",
            "RESTful API Design",
            "REST uses HTTP methods for operations: GET (retrieve), POST (create), PUT (update), DELETE (remove). " +
            "Endpoints should be resource-based (/users, /products). " +
            "Use proper HTTP status codes: 200 OK, 201 Created, 400 Bad Request, 404 Not Found.",
            Arrays.asList("api", "rest", "design", "http")
        ));
        
        addDocument(new Document(
            "api-2",
            "API Response Formats",
            "JSON is standard for API responses. Include status, data, and error fields. " +
            "Use consistent naming conventions (camelCase or snake_case). " +
            "Document API with OpenAPI/Swagger specs.",
            Arrays.asList("api", "json", "response", "format")
        ));
        
        // RAG and AI knowledge
        addDocument(new Document(
            "ai-1",
            "RAG - Retrieval-Augmented Generation",
            "RAG combines retrieval and generation. System retrieves relevant context from knowledge base. " +
            "Context is augmented into the prompt. LLM generates response using context. " +
            "Improves accuracy and prevents hallucinations.",
            Arrays.asList("rag", "ai", "llm", "generation")
        ));
        
        addDocument(new Document(
            "ai-2",
            "Prompt Engineering",
            "Well-crafted prompts improve LLM responses. Use clear instructions and examples. " +
            "System prompts set behavior. Few-shot examples guide the model. " +
            "Context injection provides relevant information.",
            Arrays.asList("prompt", "engineering", "llm", "ai")
        ));
        
        log.info("RAG: Initialized knowledge base with {} documents", knowledgeBase.size());
    }
    
    /**
     * Calculate similarity score between query and document
     * Uses simple keyword matching with tag consideration
     */
    private double calculateSimilarity(String query, Document doc) {
        double score = 0.0;
        String lowerQuery = query.toLowerCase();
        String lowerContent = doc.getContent().toLowerCase();
        String lowerTitle = doc.getTitle().toLowerCase();
        
        // Title match (higher weight)
        if (lowerTitle.contains(lowerQuery)) {
            score += 0.5;
        }
        
        // Content matches (word-by-word)
        String[] queryWords = lowerQuery.split("\\s+");
        for (String word : queryWords) {
            if (word.length() > 2) { // Ignore short words
                if (lowerContent.contains(word)) {
                    score += 0.1;
                }
                if (lowerTitle.contains(word)) {
                    score += 0.15;
                }
            }
        }
        
        // Tag matches (medium weight)
        for (String tag : doc.getTags()) {
            if (lowerQuery.contains(tag.toLowerCase())) {
                score += 0.2;
            }
            for (String word : queryWords) {
                if (tag.toLowerCase().contains(word)) {
                    score += 0.15;
                }
            }
        }
        
        // Normalize score (0.0 to 1.0)
        return Math.min(score, 1.0);
    }
}

