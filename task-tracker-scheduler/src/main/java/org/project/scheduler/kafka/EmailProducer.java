package org.project.scheduler.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.common.dto.EmailMessageDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.email-sending}")
    private String emailTopic;

    public void sendEmail(EmailMessageDto emailMessageDto) {
        try {
            String json = objectMapper.writeValueAsString(emailMessageDto);
            kafkaTemplate.send(emailTopic, emailMessageDto.to(), json);
        } catch (Exception e) {
            log.error("Failed to send email to " + emailMessageDto.to(), e);
        }
    }
}
