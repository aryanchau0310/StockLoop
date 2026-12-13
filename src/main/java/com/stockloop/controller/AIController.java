
package com.stockloop.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.stockloop.service.AdaptionAiService;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AdaptionAiService adaptionAiService;

    public AIController(AdaptionAiService adaptionAiService) {
        this.adaptionAiService = adaptionAiService;
    }

    @PostMapping("/test")
    public ResponseEntity<Map<String, String>> testConnection() {

        String response = adaptionAiService.testConnection();

        return ResponseEntity.ok(
                Map.of(
                        "status", "SUCCESS",
                        "provider", "Adaption AI",
                        "response", response
                )
        );
    }
}
