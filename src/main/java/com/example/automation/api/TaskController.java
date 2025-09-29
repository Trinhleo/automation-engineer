package com.example.automation.api;

import com.example.automation.api.dto.TaskDtos.*;
import com.example.automation.application.TaskService;
import com.example.automation.domain.TaskStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@RequestBody CreateTaskRequest request) {
        var created = service.create(request.title());
        var body = TaskResponse.from(created);
        return ResponseEntity.created(URI.create("/api/tasks/" + body.id())).body(body);
    }

    @GetMapping
    public List<TaskResponse> list() {
        return service.list().stream().map(TaskResponse::from).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable long id) {
        return TaskResponse.from(service.get(id));
    }

    @PatchMapping("/{id}/title")
    public TaskResponse updateTitle(@PathVariable long id, @RequestBody UpdateTaskTitleRequest request) {
        return TaskResponse.from(service.updateTitle(id, request.title()));
    }

    @PatchMapping("/{id}/status")
    public TaskResponse updateStatus(@PathVariable long id, @RequestBody UpdateTaskStatusRequest request) {
        TaskStatus status = request.status();
        return TaskResponse.from(service.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
