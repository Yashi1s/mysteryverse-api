package com.mysteryverse.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@RestController
@RequestMapping("/api/ai")
public class AiHintController {

    @Value("${groq.api.key}")
    private String groqApiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/hint")
    public String getHint(@RequestBody HintRequest request) {

        try {
            String prompt =
                    "Give a short 1-2 sentence hint (no answer) for: "
                    + request.question()
                    + " Options: "
                    + request.options();

            String escapedPrompt = prompt
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\r", "\\r")
                    .replace("\n", "\\n");

            String json = """
                    {
                      "model": "openai/gpt-oss-20b",
                      "messages": [
                        {
                          "role": "user",
                          "content": "%s"
                        }
                      ],
                      "max_completion_tokens": 150,
                      "temperature": 0.4
                    }
                    """.formatted(escapedPrompt);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "https://api.groq.com/openai/v1/chat/completions"
                    ))
                    .header(
                            HttpHeaders.CONTENT_TYPE,
                            MediaType.APPLICATION_JSON_VALUE
                    )
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + groqApiKey
                    )
                    .POST(
                            HttpRequest.BodyPublishers.ofString(json)
                    )
                    .build();

            HttpResponse<String> response =
                    httpClient.send(
                            httpRequest,
                            HttpResponse.BodyHandlers.ofString()
                    );

            if (response.statusCode() < 200 ||
                response.statusCode() >= 300) {

                return "{\"error\":\"Groq API error: "
                        + response.statusCode()
                        + "\"}";
            }

            JsonNode root = objectMapper.readTree(response.body());

            String hint = root
                    .path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText(
                            "Think carefully about the core concept!"
                    );

            String safeHint =
                    objectMapper.writeValueAsString(hint);

            return "{\"content\":[{\"text\":" + safeHint + "}]}";

        } catch (Exception e) {

            return "{\"error\":\"AI hint unavailable\"}";
        }
    }

    public record HintRequest(
            String question,
            String options
    ) {
    }
}