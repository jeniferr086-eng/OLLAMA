package com.devassistant.rag;

import java.util.List;

/**
 * Interface for RAG context retrieval strategies
 */
public interface RagContextRetriever {
    /**
     * Retrieve relevant documents based on query
     */
    List<Document> retrieve(String query, int topK);
    
    /**
     * Add a document to the knowledge base
     */
    void addDocument(Document doc);
    
    /**
     * Get all documents
     */
    List<Document> getAllDocuments();
    
    /**
     * Initialize with default documents
     */
    void initializeDefaultDocuments();
}

