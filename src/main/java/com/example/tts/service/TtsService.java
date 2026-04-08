package com.example.tts.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class TtsService {

    @Value("${voicerss.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public byte[] synthesize(String text, String language, int speed) {
        String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8);

        String url = String.format(
                "https://api.voicerss.org/?key=%s&hl=%s&src=%s&c=MP3&f=44khz_16bit_stereo&r=%d",
                apiKey, language, encodedText, speed
        );

        // Логуємо URL (без ключа для безпеки)
        System.out.println("=== TTS Request ===");
        System.out.println("Language: " + language);
        System.out.println("Text: " + text);

        ResponseEntity<byte[]> response = restTemplate.getForEntity(url, byte[].class);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            byte[] body = response.getBody();

            // ======= КЛЮЧОВА ПЕРЕВІРКА =======
            // VoiceRSS повертає помилки як текст, перевіряємо
            String bodyStart = new String(body, 0, Math.min(body.length, 100), StandardCharsets.UTF_8);
            System.out.println("Response starts with: " + bodyStart);
            System.out.println("Response size: " + body.length + " bytes");

            if (bodyStart.startsWith("ERROR")) {
                throw new RuntimeException("VoiceRSS помилка: " + bodyStart);
            }
            // ==================================

            return body;
        }

        throw new RuntimeException("Помилка HTTP: " + response.getStatusCode());
    }
}