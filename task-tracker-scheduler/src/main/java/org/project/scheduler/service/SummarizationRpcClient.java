package org.project.scheduler.service;

import lombok.RequiredArgsConstructor;
import org.project.common.dto.SummarizationRequestDto;
import org.project.common.dto.SummarizationResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SummarizationRpcClient {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final RpcPendingRegistry pendingRegistry;
    @Value("${kafka.topics.summarization-request}")
    private String requestTopic;
    @Value("${kafka.rpc.timeout-ms}")
    private long timeoutMs;
    public String generateReport(SummarizationRequestDto requestDto) throws Exception {
        String requestId = UUID.randomUUID().toString();
        pendingRegistry.register(requestId);
        SummarizationRequestDto requestWithId = new SummarizationRequestDto(
                requestId,
                requestDto.userId(),
                requestDto.userEmail(),
                requestDto.tasks()
        );
        String json = jsonMapper.writeValueAsString(requestWithId);
        kafkaTemplate.send(requestTopic, requestId, json);
        String responseJson = pendingRegistry.await(requestId, timeoutMs);
        SummarizationResponseDto responseDto = jsonMapper.readValue(responseJson, SummarizationResponseDto.class);
        return responseDto.response();
    }
}
