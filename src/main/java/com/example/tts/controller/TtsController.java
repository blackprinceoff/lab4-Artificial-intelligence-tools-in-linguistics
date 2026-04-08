package com.example.tts.controller;

import com.example.tts.service.TtsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class TtsController {

    private final TtsService ttsService;

    public TtsController(TtsService ttsService) {
        this.ttsService = ttsService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/api/synthesize")
    @ResponseBody
    public ResponseEntity<?> synthesize(
            @RequestParam("text") String text,
            @RequestParam(value = "language", defaultValue = "uk-ua") String language,
            @RequestParam(value = "speed", defaultValue = "0") int speed
    ) {
        try {
            byte[] audioBytes = ttsService.synthesize(text, language, speed);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"speech.mp3\"")
                    .contentType(MediaType.valueOf("audio/mpeg"))
                    .body(audioBytes);

        } catch (RuntimeException e) {
            // Повертаємо текст помилки на фронтенд
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(e.getMessage());
        }
    }
}