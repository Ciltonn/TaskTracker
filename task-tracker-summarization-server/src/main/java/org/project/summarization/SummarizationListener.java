package org.project.summarization;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.common.dto.SummarizationRequestDto;
import org.project.common.dto.SummarizationResponseDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.stream.Collectors;
@Slf4j
@Component
@RequiredArgsConstructor
public class SummarizationListener {
    private static final String RESPONSE_TOPIC = "SUMMARIZATION_RESPONSE";

    private final LlmClient llmClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "SUMMARIZATION_REQUEST", groupId = "summarization-server-group")
    public void handleRequest(String request,
                              @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {
        try {
            SummarizationRequestDto summarizationRequestDto  = objectMapper.readValue(request, SummarizationRequestDto.class);
            String prompt = buildPrompt(summarizationRequestDto);
            String report = llmClient.generateReport(prompt);
            SummarizationResponseDto response = new SummarizationResponseDto(
                    summarizationRequestDto.id(),
                    report
            );
            kafkaTemplate.send(RESPONSE_TOPIC, summarizationRequestDto.id(), objectMapper.writeValueAsString(response));
            log.info("Generate report for user {}", key);
        } catch (Exception e) {
            log.error("Failed to generate report for user {}", key, e);
        }
    }

    private String buildPrompt(SummarizationRequestDto request) {
        String tasksSummary = request.tasks().stream()
                .map(t -> String.format("- %s (%s%s)",
                        t.title(),
                        t.status(),
                        true ? ", сделано сегодня" : ""))
                .collect(Collectors.joining("\n"));

        return String.format("""
                Пользователь: %s
                Задачи за последние сутки:
                %s
                
                Составь отчёт: сколько задач сделано, сколько осталось, краткий дружелюбный вывод.
                """, request.userEmail(), tasksSummary);
    }
}
