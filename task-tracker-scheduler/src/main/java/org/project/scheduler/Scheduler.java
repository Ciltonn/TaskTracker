package org.project.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.common.dto.EmailMessageDto;
import org.project.common.dto.SummarizationRequestDto;
import org.project.scheduler.kafka.EmailProducer;
import org.project.scheduler.model.Task;
import org.project.scheduler.model.User;
import org.project.scheduler.repository.TaskRepository;
import org.project.scheduler.repository.UserRepository;
import org.project.scheduler.service.SummarizationRpcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class Scheduler {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final SummarizationRpcClient rpcClient;
    private final EmailProducer emailProducer;

    @Scheduled(cron = "${scheduler.daily-report-cron}")

    public void generateReports() {
        try {
            List<User> users = userRepository.findAll();
            if (users.isEmpty()) {
                return;
            }
            for (User user : users) {
                try {
                    processUser(user);
                } catch (Exception e) {
                    log.error("Failed to process user {}", user.getId(), e);
                }
            }
        } catch (Exception e) {
            log.error("Failed process by List<User>", e);
        }
    }

    private void processUser(User user) throws Exception {
        List<Task> tasks = taskRepository.findTaskByUserId(user.getId());
        if (tasks.isEmpty()) {
            log.info("Tasks by user is empty " + user.getId());
            return;
        }
        List<SummarizationRequestDto.TaskDtoRequest> tasksDto = tasks.stream()
                .map(t -> new SummarizationRequestDto.TaskDtoRequest(
                        t.getTitle(),
                        t.getDescription(),
                        t.getStatus().name()))
                .toList();
        SummarizationRequestDto requestDto = new SummarizationRequestDto(
                null,
                user.getId(),
                user.getEmail(),
                tasksDto
        );
        String reportText = rpcClient.generateReport(requestDto);
        emailProducer.sendEmail(new EmailMessageDto(
                user.getEmail(),
                "Ежедневный отчёт по задачам",
                reportText
        ));
    }
}
