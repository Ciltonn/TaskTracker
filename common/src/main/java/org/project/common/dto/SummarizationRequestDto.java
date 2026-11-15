package org.project.common.dto;

import java.util.List;

public record SummarizationRequestDto (
        String id,
        Long userId,
        String userEmail,
        List<TaskDtoRequest> tasks
) {
   public record TaskDtoRequest (
           String title,
           String description,
           String status) {

   }
}
