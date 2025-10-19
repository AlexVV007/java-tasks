package task.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import task.model.Task;
import task.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        task = Task.builder()
                .taskId(1L)
                .taskText("Test task")
                .userId(1L)
                .createDate(LocalDateTime.now())
                .build();
    }

    @Test
    void getAllTasks_WhenTasksExist_ReturnsTaskList() {
        when(taskRepository.findAllIsDeleteFalse()).thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertEquals("Test task", result.get(0).getTaskText());
        verify(taskRepository).findAllIsDeleteFalse();
    }

    @Test
    void getUserTasks_ValidUserId_ReturnsTasks() {
        when(taskRepository.findByUserIdAndIsDeleteFalse(1L)).thenReturn(List.of(task));

        List<Task> result = taskService.getUserTasks(1L);

        assertEquals(1, result.size());
        verify(taskRepository).findByUserIdAndIsDeleteFalse(1L);
    }

    @Test
    void getUserTasksPending_OnlyIncompleteTasks_ReturnsPending() {
        when(taskRepository.findByUserIdAndIsCompleteFalseAndIsDeleteFalse(1L)).thenReturn(List.of(task));

        List<Task> result = taskService.getUserTasksPending(1L);

        assertEquals(1, result.size());
        assertFalse(result.get(0).getIsComplete());
        verify(taskRepository).findByUserIdAndIsCompleteFalseAndIsDeleteFalse(1L);
    }

    @Test
    void createTask_ValidTask_SavesTask() {
        when(taskRepository.save(task)).thenReturn(task);

        Task created = taskService.createTask(task);

        assertNotNull(created);
        assertEquals("Test task", created.getTaskText());
        verify(taskRepository).save(task);
    }

    @Test
    void deleteTask_ValidId_CallsRepositoryMarkAsDeleted() {
        taskService.deleteTask(1L);

        verify(taskRepository).markAsDeleted(1L);
    }
}
