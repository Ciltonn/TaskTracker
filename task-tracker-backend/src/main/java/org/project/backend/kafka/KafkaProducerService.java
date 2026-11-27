package org.project.backend.kafka;

import lombok.RequiredArgsConstructor;
import org.project.common.dto.EmailMessageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {
    private static final String EMAIL_TOPIC = "EMAIL_SENDING_TASKS";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public void sendEmail(EmailMessageDto emailMessageDto) {
        String json = jsonMapper.writeValueAsString(emailMessageDto);
        kafkaTemplate.send(EMAIL_TOPIC, emailMessageDto.to(), json);


    }
}
