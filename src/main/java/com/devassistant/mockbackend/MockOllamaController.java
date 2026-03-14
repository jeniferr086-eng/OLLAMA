package com.devassistant.mockbackend;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/generate")
public class MockOllamaController {
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> generate(@RequestBody Map<String, Object> request) {
        String prompt = (String) request.getOrDefault("prompt", "");
        Map<String, String> response = new HashMap<>();
        response.put("result", "[MOCK LLM] You asked: " + prompt);
        return response;
    }
}

