package com.devassistant.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebClientConfig {

    @Value("${ollama.url}")
    private String ollamaUrl;

    @Bean(name = "ollamaWebClient")
    public WebClient ollamaWebClient() {
        // Configure connection pool with timeouts to prevent hanging
        ConnectionProvider connectionProvider = ConnectionProvider.builder("custom")
                .maxConnections(10)
                .maxIdleTime(Duration.ofSeconds(30))
                .maxLifeTime(Duration.ofMinutes(5))
                .pendingAcquireTimeout(Duration.ofSeconds(10))    // Connection acquisition timeout
                .pendingAcquireMaxCount(50)
                .build();
        
        // Create HttpClient with proper timeouts to prevent hanging
        HttpClient httpClient = HttpClient.create(connectionProvider)
                .responseTimeout(Duration.ofSeconds(120))          // Response timeout: 120 sec
                .doOnConnected(conn ->
                    conn.addHandlerLast(new ReadTimeoutHandler(120, TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(10, TimeUnit.SECONDS))
                );
        
        return WebClient.builder()
                .baseUrl(ollamaUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
