package com.example.automation.worker;

import com.example.automation.application.TaskService;
import com.example.automation.domain.Task;
import com.example.automation.domain.TaskStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class ScheduledWorker {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScheduledWorker.class);

    private final TaskService taskService;

    public ScheduledWorker(TaskService taskService) {
        this.taskService = taskService;
    }

    @Scheduled(fixedRateString = "${worker.fixed-rate:30000}")
    public void performTask() {
        try {
            var now = LocalDateTime.now();
            var tasks = taskService.list();
            if (tasks.isEmpty()) {
                var created = taskService.create("Auto-generated task @ " + now);
                LOGGER.info("[Worker] No tasks found. Created task id={} title='{}'", created.getId(), created.getTitle());
                return;
            }

            Optional<Task> pending = tasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).findFirst();
            if (pending.isPresent()) {
                Task t = pending.get();
                taskService.updateStatus(t.getId(), TaskStatus.IN_PROGRESS);
                LOGGER.info("[Worker] Promoted task id={} to IN_PROGRESS at {}", t.getId(), now);
            } else {
                LOGGER.info("[Worker] No PENDING tasks to promote at {}. Total tasks: {}", now, tasks.size());
            }
        } catch (Exception ex) {
            // Avoid crashing the scheduler; just log and continue next tick
            LOGGER.error("[Worker] Error while processing scheduled task: {}", ex.toString(), ex);
        }
    }
}