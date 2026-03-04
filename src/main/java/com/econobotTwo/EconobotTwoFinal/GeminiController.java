package com.econobotTwo.EconobotTwoFinal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/ask")
    public ResponseEntity<?> askGemini(@RequestBody Map<String, Object> body) {
        String prompt = (String) body.get("prompt");
        Long userId = Long.valueOf(body.get("userId").toString());
        try {
            // Call your Gemini service
            String response = geminiService.generatePrompt(prompt, userId, 1); // 1 = student role
            return ResponseEntity.ok(Map.of("response", response));

        } catch (Exception e) {
            // Catch any checked exception thrown by generatePrompt()
            e.printStackTrace(); // log the error
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage())); // return JSON error
        }
    }
}
