package com.itb.inf3bn.givenet.controller;

import com.itb.inf3bn.givenet.dto.ChatIADTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/ia")
public class ChatIAController {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody ChatIADTO dto) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String systemPrompt = "Você é um assistente virtual da plataforma Give Net, uma plataforma de doações para ONGs. " +
            "Responda sempre em português, de forma amigável e objetiva. " +
            "Ajude os usuários com dúvidas sobre doações, ONGs parceiras, agendamento de coletas e uso da plataforma.";

        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", systemPrompt + "\n\nUtilizador: " + dto.getMensagem());

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(textPart));

        Map<String, Object> body = new HashMap<>();
        body.put("contents", List.of(content));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + geminiApiKey;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, request, Map.class);

            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
            Map<String, Object> candidate = candidates.get(0);
            Map<String, Object> contentResp = (Map<String, Object>) candidate.get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) contentResp.get("parts");
            String resposta = String.valueOf(parts.get(0).get("text"));

            Map<String, String> resultado = new HashMap<>();
            resultado.put("resposta", resposta);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> erro = new HashMap<>();
            erro.put("resposta", "Erro ao contactar a IA: " + e.getMessage());
            return ResponseEntity.status(500).body(erro);
        }
    }
}
