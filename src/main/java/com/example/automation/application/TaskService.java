package com.example.automation.application;

import com.example.automation.domain.Task;
import com.example.automation.domain.TaskRepository;
import com.example.automation.domain.TaskStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        Task task = new Task(title.trim());
        return repository.save(task);
    }

    @Transactional(readOnly = true)
    public List<Task> list() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Task get(long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
    }

    public Task updateTitle(long id, String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        Task task = get(id);
        task.setTitle(title.trim());
        return repository.save(task);
    }

    public Task updateStatus(long id, TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("status must not be null");
        }
        Task task = get(id);
        task.setStatus(status);
        return repository.save(task);
    }

    public void delete(long id) {
        repository.deleteById(id);
    }
}
