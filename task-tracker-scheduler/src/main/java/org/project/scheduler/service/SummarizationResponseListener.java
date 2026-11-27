package org.project.scheduler.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.common.dto.SummarizationResponseDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class SummarizationResponseListener {
    private final RpcPendingRegistry pendingRegistry;
    private final ObjectMapper objectMapper;
    @KafkaListener(topics = "${kafka.topic.summarization-response}",
            groupId = "scheduler-group")
    public void onResponse(String message) {
        try{
            SummarizationResponseDto responseDto = objectMapper.readValue(message, SummarizationResponseDto.class);
            pendingRegistry.complete(responseDto.id(), message);
        } catch (Exception e) {
            log.error("Fail to parse response");
        }
    }
}
