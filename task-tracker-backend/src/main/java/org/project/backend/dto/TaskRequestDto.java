package org.project.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.project.backend.tasks.model.Status;
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
public class TaskRequestDto {
    @NotBlank(message = "Title cannot be empty")
    private String title;
    private String description;
    private Status status;
}
