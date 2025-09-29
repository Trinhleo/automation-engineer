package com.example.automation.api.dto;

import com.example.automation.domain.Task;
import com.example.automation.domain.TaskStatus;

import java.time.Instant;

public final class TaskDtos {

    private TaskDtos() {}

    public record CreateTaskRequest(String title) {}

    public record UpdateTaskTitleRequest(String title) {}

    public record UpdateTaskStatusRequest(TaskStatus status) {}

    public record TaskResponse(Long id, String title, TaskStatus status, Instant createdAt) {
        public static TaskResponse from(Task t) {
            return new TaskResponse(t.getId(), t.getTitle(), t.getStatus(), t.getCreatedAt());
        }
    }
}
