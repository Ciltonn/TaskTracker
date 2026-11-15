package org.project.backend.dto;

import org.project.backend.tasks.model.Status;

import java.time.LocalDateTime;

public record TaskResponseDto(
        Long id,
        String title,
        String description,
        Status status,
        LocalDateTime completedAt
) {
}
