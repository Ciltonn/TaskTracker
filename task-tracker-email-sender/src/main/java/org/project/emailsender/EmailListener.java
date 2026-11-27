package org.project.emailsender;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.common.dto.EmailMessageDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailListener {
    private final JavaMailSender javaMailSender;
    private final JsonMapper jsonMapper;

    @KafkaListener(topics = "EMAIL_SENDING_TASKS", groupId = "email-sender-group")
    public void handleEmail(String messageJson) {
        try {
            EmailMessageDto messageDto = jsonMapper.readValue(messageJson, EmailMessageDto.class);
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(messageDto.to());
                message.setSubject(messageDto.title());
                message.setText(messageDto.message());
                message.setFrom("noreply@tasktracker.local");
                javaMailSender.send(message);
                log.info("Email sent to {}", message.getTo());
            } catch (Exception e) {
                log.error("Failed to send message to {}", messageDto.to(), e);
            }
        } catch (Exception e) {
            log.error("Failed to parse email message: {}", messageJson, e);
        }
    }
}
