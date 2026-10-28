package org.project.backend.dto;

import org.project.backend.tasks.model.Status;

public record TaskDto(String title, String description, Status status) {
}
