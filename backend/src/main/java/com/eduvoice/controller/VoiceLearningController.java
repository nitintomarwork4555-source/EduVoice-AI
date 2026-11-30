package com.eduvoice.controller;

import com.eduvoice.service.EduVoiceService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/voice")
public class VoiceLearningController {

    private final EduVoiceService eduVoiceService;

    public VoiceLearningController(EduVoiceService eduVoiceService) {
        this.eduVoiceService = eduVoiceService;
    }

    @PostMapping("/ask")
    public Map<String, Object> askQuestion(@RequestBody Map<String, String> request) {

        String query = request.get("query");
        String language = request.get("language");
        String context = request.get("context");

        return eduVoiceService.processStudentQuery(query, language, context);
    }
}