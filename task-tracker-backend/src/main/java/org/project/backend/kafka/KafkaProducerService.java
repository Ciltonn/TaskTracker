package org.project.backend.kafka;

import org.progect.common.dto.EmailMessageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {
    private static final String EMAIL_TOPIC = "EMAIL_SENDING_TASKS";
    private final KafkaTemplate<String, EmailMessageDto> kafkaTemplate;
    @Autowired
    public KafkaProducerService(KafkaTemplate<String, EmailMessageDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public void sendEmail(EmailMessageDto emailMessageDto) {
        kafkaTemplate.send(EMAIL_TOPIC, emailMessageDto);
    }
}
