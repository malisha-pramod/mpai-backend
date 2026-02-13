package com.mpai.backend.controller;

import com.mpai.backend.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {

    @Autowired
    private AiService aiService;

    @GetMapping("/api/ai/chat")
    public String chat(@RequestParam String message) {
        return aiService.getAiResponse(message);
    }
}