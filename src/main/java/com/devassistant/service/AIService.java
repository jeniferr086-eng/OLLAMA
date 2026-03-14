package com.devassistant.service;

import com.devassistant.rag.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class AIService {
    private final WebClient ollamaWebClient;
    private final RagService ragService;
    
    @Value("${ollama.url}")
    private String ollamaUrl;

    public AIService(@Qualifier("ollamaWebClient") WebClient ollamaWebClient,
                    RagService ragService) {
        this.ollamaWebClient = ollamaWebClient;
        this.ragService = ragService;
    }

    /**
     * Call Ollama with RAG-augmented prompt
     * 
     * @param prompt User's input prompt
     * @param systemPrompt System instruction for the model
     * @return AI-generated response
     */
    public Mono<String> callOllama(String prompt, String systemPrompt) {
        // Step 1: Augment prompt with RAG context
        String augmentedPrompt = ragService.augmentPromptWithRag(prompt, systemPrompt);
        
        log.info("AIService: Calling Ollama with augmented prompt (RAG enabled)");
        log.info("AIService: Augmented prompt size: {} characters", augmentedPrompt.length());
        
        // Step 2: Build request body for Ollama
        Map<String, Object> body = new HashMap<>();
        body.put("model", "phi");  // Using phi model (installed in Ollama)
        body.put("prompt", augmentedPrompt);
        body.put("stream", false);
        
        log.debug("AIService: Sending request to Ollama");
        
        // Step 3: Make non-blocking call to Ollama with increased timeout for phi model
        return ollamaWebClient.post()
                .uri("/api/generate")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(240))  // Increased to 240s (4 min) for phi model processing
                .map(resp -> (String) resp.getOrDefault("response", "No response from Ollama"))
                .doOnNext(r -> log.info("AIService: Ollama response received: {} chars", r.length()))
                .onErrorResume(WebClientResponseException.class, ex -> {
                    log.error("AIService: Ollama HTTP error: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
                    return Mono.just("ERROR [HTTP " + ex.getStatusCode() + "]: " + ex.getResponseBodyAsString());
                })
                .onErrorResume(java.util.concurrent.TimeoutException.class, ex -> {
                    log.error("AIService: Ollama timeout after 240 seconds - phi model unresponsive or overloaded");
                    return Mono.just("ERROR: Ollama timeout (240 seconds) - The phi model is taking too long. Try restarting Ollama or use a faster model.");
                })
                .onErrorResume(ex -> {
                    log.error("AIService: Ollama connection error - Type: {} - Message: {}", ex.getClass().getSimpleName(), ex.getMessage(), ex);
                    if (ex.getMessage() != null && ex.getMessage().contains("refused")) {
                        return Mono.just("ERROR: Cannot connect to Ollama (connection refused). Make sure Ollama is running on port 11434");
                    }
                    return Mono.just("ERROR: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
                });
    }

    /**
     * Get RAG service for managing knowledge base
     */
    public RagService getRagService() {
        return ragService;
    }
}
