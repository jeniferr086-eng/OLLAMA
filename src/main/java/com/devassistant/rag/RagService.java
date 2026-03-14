package com.devassistant.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG Service: Orchestrates Retrieval-Augmented Generation
 * - Retrieves relevant context from knowledge base
 * - Augments user prompts with context
 * - Ranks and selects best documents
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {
    
    private final RagContextRetriever contextRetriever;
    
    private static final int DEFAULT_TOP_K = 1;  // Reduced from 2 to 1 document
    private static final String CONTEXT_SEPARATOR = "\n---\n";
    private static final int MAX_PROMPT_SIZE = 1500;  // Reduced from 3000 to 1500 chars
    private static final int MAX_CONTENT_PER_DOC = 250;  // Reduced from 500 to 250 chars
    
    /**
     * Retrieve and augment prompt with RAG context
     * 
     * @param userQuery The user's input query
     * @param systemPrompt The system instruction
     * @return Augmented prompt with context
     */
    public String augmentPromptWithRag(String userQuery, String systemPrompt) {
        log.info("RAG: Ultra-minimal augmentation (100 chars max)");
        
        // Retrieve ONE document only
        List<Document> docs = contextRetriever.retrieve(userQuery, 1);
        
        if (docs.isEmpty()) {
            return systemPrompt + "\n\nUSER QUERY: " + userQuery;
        }
        
        // Truncate to 100 chars max
        String context = docs.get(0).getContent();
        if (context.length() > 100) {
            context = context.substring(0, 100) + "...";
        }
        
        log.info("RAG: Using 1 doc, context: {} chars", context.length());
        
        StringBuilder prompt = new StringBuilder();
        prompt.append(systemPrompt).append("\n\n");
        prompt.append("CONTEXT: ").append(context).append("\n\n");
        prompt.append("USER QUERY: ").append(userQuery).append("\n");
        
        return prompt.toString();
    }
    
    // DISABLED: Original RAG logic
    /*
    public String augmentPromptWithRag_DISABLED(String userQuery, String systemPrompt) {
        log.info("RAG: Starting augmentation for query: {}", userQuery);
        
        // Step 1: Retrieve relevant documents
        List<Document> retrievedDocs = contextRetriever.retrieve(userQuery, DEFAULT_TOP_K);
        
        if (retrievedDocs.isEmpty()) {
            log.warn("RAG: No relevant documents found, using base prompt");
            return buildAugmentedPrompt(systemPrompt, userQuery, List.of());
        }
        
        // Step 2: Filter by minimum relevance score (much stricter filter to reduce memory)
        List<Document> relevantDocs = retrievedDocs.stream()
            .filter(doc -> doc.getRelevanceScore() >= 0.3)  // Increased from 0.2 to be much more selective
            .limit(1)  // Limit to top 1 document max (reduced from 2)
            .collect(Collectors.toList());
        
        log.info("RAG: Found {} highly relevant documents with score >= 0.2", relevantDocs.size());
        relevantDocs.forEach(doc -> log.debug("RAG: Using doc '{}' with score {}", doc.getTitle(), doc.getRelevanceScore()));
        
        // Step 3: Build augmented prompt
        return buildAugmentedPrompt(systemPrompt, userQuery, relevantDocs);
    }
    */
    
    /**
     * Build the final augmented prompt with size limits
     */
    private String buildAugmentedPrompt(String systemPrompt, String userQuery, 
                                       List<Document> retrievedDocs) {
        StringBuilder prompt = new StringBuilder();
        
        // 1. System prompt
        prompt.append(systemPrompt).append("\n\n");
        
        // 2. Context section (if documents retrieved)
        if (!retrievedDocs.isEmpty()) {
            prompt.append("=== RELEVANT CONTEXT ===\n");
            for (int i = 0; i < retrievedDocs.size(); i++) {
                Document doc = retrievedDocs.get(i);
                
                // Truncate document content to avoid overwhelming the model
                String content = doc.getContent();
                if (content.length() > MAX_CONTENT_PER_DOC) {
                    content = content.substring(0, MAX_CONTENT_PER_DOC) + "...";
                }
                
                prompt.append(String.format("[%d] %s (relevance: %.2f)\n", 
                    i + 1, doc.getTitle(), doc.getRelevanceScore()));
                prompt.append(content).append("\n");
                if (i < retrievedDocs.size() - 1) {
                    prompt.append(CONTEXT_SEPARATOR);
                }
                
                // Stop adding documents if prompt gets too large
                if (prompt.length() > MAX_PROMPT_SIZE * 0.7) {
                    log.warn("RAG: Stopping context addition - prompt size approaching limit");
                    break;
                }
            }
            prompt.append("\n=== END CONTEXT ===\n\n");
        }
        
        // 3. User query
        prompt.append("USER QUERY: ").append(userQuery).append("\n\n");
        
        // 4. Instructions for using context
        if (!retrievedDocs.isEmpty()) {
            prompt.append("Use the provided context to inform your response. ");
            prompt.append("Reference specific context items when relevant.\n");
        }
        
        // Final truncation if needed
        if (prompt.length() > MAX_PROMPT_SIZE) {
            log.warn("RAG: Prompt exceeds max size ({} > {}), truncating", prompt.length(), MAX_PROMPT_SIZE);
            String truncated = prompt.substring(0, MAX_PROMPT_SIZE);
            // Try to truncate at a clean boundary
            int lastNewline = truncated.lastIndexOf("\n");
            if (lastNewline > MAX_PROMPT_SIZE - 500) {
                truncated = truncated.substring(0, lastNewline);
            }
            prompt = new StringBuilder(truncated + "\n\n[Context truncated for token limits]");
        }
        
        log.debug("RAG: Augmented prompt length: {} characters (max: {})", prompt.length(), MAX_PROMPT_SIZE);
        
        return prompt.toString();
    }
    
    /**
     * Get all available documents in knowledge base
     */
    public List<Document> getKnowledgeBase() {
        return contextRetriever.getAllDocuments();
    }
    
    /**
     * Add custom document to knowledge base
     */
    public void addCustomDocument(String id, String title, String content, List<String> tags) {
        Document doc = new Document(id, title, content, tags);
        contextRetriever.addDocument(doc);
        log.info("RAG: Added custom document '{}' to knowledge base", title);
    }
}




