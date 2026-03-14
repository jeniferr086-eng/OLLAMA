package com.devassistant.rag;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

/**
 * Represents a document in the knowledge base for RAG
 */
@Data
@AllArgsConstructor
public class Document {
    private String id;
    private String title;
    private String content;
    private List<String> tags;
    private double relevanceScore;
    
    public Document(String id, String title, String content, List<String> tags) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.tags = tags;
        this.relevanceScore = 0.0;
    }
}

