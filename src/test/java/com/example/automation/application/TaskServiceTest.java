package com.example.automation.application;

import com.example.automation.domain.Task;
import com.example.automation.domain.TaskRepository;
import com.example.automation.domain.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskServiceTest {

    @Autowired
    private TaskRepository taskRepository;

    private TaskService service(TaskRepository repo) {
        return new TaskService(repo);
    }

    @Test
    void create_and_get_and_delete_flow() {
        TaskService svc = service(taskRepository);

        Task created = svc.create("My Task");
        assertNotNull(created.getId());
        assertEquals(TaskStatus.PENDING, created.getStatus());

        Task fetched = svc.get(created.getId());
        assertEquals("My Task", fetched.getTitle());

        svc.delete(created.getId());
        assertThrows(IllegalArgumentException.class, () -> svc.get(created.getId()));
    }

    @Test
    void create_shouldRejectBlankTitle() {
        TaskService svc = service(taskRepository);
        assertThrows(IllegalArgumentException.class, () -> svc.create(" "));
        assertThrows(IllegalArgumentException.class, () -> svc.create(null));
    }

    @Test
    void updateTitle_and_updateStatus() {
        TaskService svc = service(taskRepository);
        Task t = svc.create("A");

        Task updatedTitle = svc.updateTitle(t.getId(), "B");
        assertEquals("B", updatedTitle.getTitle());

        Task updatedStatus = svc.updateStatus(t.getId(), TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, updatedStatus.getStatus());

        assertThrows(IllegalArgumentException.class, () -> svc.updateTitle(t.getId(), " "));
        assertThrows(IllegalArgumentException.class, () -> svc.updateStatus(t.getId(), null));
    }

    @Test
    void get_notFound_throws() {
        TaskService svc = service(taskRepository);
        assertThrows(IllegalArgumentException.class, () -> svc.get(9999L));
    }
}
