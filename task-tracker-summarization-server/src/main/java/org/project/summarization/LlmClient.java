package org.project.summarization;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class LlmClient {
    @Value("${llm.api-key}")
    private String apiKey;
    @Value("${llm.base-url}")
    private String baseUrl;
    @Value("${llm.model}")
    private String model;

    private final RestClient.Builder restClientBuilder;

    public String generateReport (String prompt) {
        RestClient restClient = restClientBuilder.baseUrl(baseUrl).build();
        Map<String, Object> body =Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "Ты-ассисстент, который составляет краткие отчеты по задачам пользователя.Максимум 5 предложений."),
                        Map.of("role", "user", "content", prompt)),
                "temperature", 0.7);

        Map response = restClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);
        List choices = (List) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new RuntimeException("LLM returned no choices: " + response);
        }
        Map firstChoice = (Map) choices.get(0);
        Map message = (Map) firstChoice.get("message");
        return (String) message.get("content");
    }
}
