package com.example.automation.api;

import com.example.automation.api.dto.TaskDtos.CreateTaskRequest;
import com.example.automation.api.dto.TaskDtos.TaskResponse;
import com.example.automation.api.dto.TaskDtos.UpdateTaskStatusRequest;
import com.example.automation.api.dto.TaskDtos.UpdateTaskTitleRequest;
import com.example.automation.application.TaskService;
import com.example.automation.domain.Task;
import com.example.automation.domain.TaskStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    static {
        // Enable Byte Buddy experimental support to allow Mockito/ByteBuddy to work on Java 25 during tests
        // See error: "Java 25 (69) is not supported by the current version of Byte Buddy ... set net.bytebuddy.experimental as a VM property"
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    private Task task(long id, String title, TaskStatus status) {
        Task t = new Task(title);
        try { // reflectively set fields not exposed by setters
            var idField = Task.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(t, id);
            var statusField = Task.class.getDeclaredField("status");
            statusField.setAccessible(true);
            statusField.set(t, status);
            var createdAtField = Task.class.getDeclaredField("createdAt");
            createdAtField.setAccessible(true);
            createdAtField.set(t, Instant.parse("2023-01-01T00:00:00Z"));
        } catch (Exception ignored) {}
        return t;
    }

    @Test
    @DisplayName("POST /api/tasks creates a task and returns 201 with Location header")
    void createTask() throws Exception {
        Task created = task(1L, "New Task", TaskStatus.PENDING);
        Mockito.when(taskService.create(eq("New Task"))).thenReturn(created);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"New Task\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/1"))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("New Task")))
                .andExpect(jsonPath("$.status", is("PENDING")));
    }

    @Test
    void listTasks() throws Exception {
        Mockito.when(taskService.list()).thenReturn(List.of(
                task(1L, "T1", TaskStatus.PENDING),
                task(2L, "T2", TaskStatus.DONE)
        ));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("T1")))
                .andExpect(jsonPath("$[1].status", is("DONE")));
    }

    @Test
    void getTaskById() throws Exception {
        Mockito.when(taskService.get(1L)).thenReturn(task(1L, "T1", TaskStatus.PENDING));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("T1")));
    }

    @Test
    void updateTitle() throws Exception {
        Mockito.when(taskService.updateTitle(1L, "Updated")).thenReturn(task(1L, "Updated", TaskStatus.PENDING));

        mockMvc.perform(patch("/api/tasks/1/title")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Updated")));
    }

    @Test
    void updateStatus() throws Exception {
        Mockito.when(taskService.updateStatus(1L, TaskStatus.IN_PROGRESS))
                .thenReturn(task(1L, "T1", TaskStatus.IN_PROGRESS));

        mockMvc.perform(patch("/api/tasks/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));
    }

    @Test
    void deleteTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());
        Mockito.verify(taskService).delete(1L);
    }
}
