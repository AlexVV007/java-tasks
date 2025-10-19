package task.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import task.model.Task;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TaskRepositoryImplTest {

    private TaskRepositoryImpl repository;
    private Task task;
    private static final LocalDateTime DATE_NOW = LocalDateTime.now();

    @BeforeEach
    void setUp() {
        repository = new TaskRepositoryImpl();

        task = Task.builder()
                .taskText("Test task 1")
                .userId(1L)
                .actionDate(DATE_NOW.plusDays(2))
                .build();
    }

    @Test
    void save_NewTask_AssignsIdAndStoresTask() {
        Task saved = repository.save(task);

        assertNotNull(saved.getTaskId(), "Id должен быть назначен");
        assertEquals(1, repository.findByIsDeleteFalse().size(), "В репозитории должен быть 1 элемент");
    }

    @Test
    void findByUserIdAndIsDeleteFalse_ExistingTasks_ReturnsCorrectTasks() {
        repository.save(task);
        repository.save(Task.builder()
                .taskText("Test task 2")
                .userId(2L)
                .actionDate(DATE_NOW.plusDays(3))
                .build()
        );

        List<Task> tasks = repository.findByUserIdAndIsDeleteFalse(1L);

        assertEquals(1, tasks.size());
        assertEquals("Test task 1", tasks.get(0).getTaskText());
    }

    @Test
    void findByUserIdAndIsDeleteFalse_NoTasksForUser_ReturnsEmptyList() {
        // не сохраняем задачи для userId=99
        List<Task> tasks = repository.findByUserIdAndIsDeleteFalse(99L);
        assertTrue(tasks.isEmpty(), "Ожидаем пустой список если задач нет для заданного пользователя");
    }

    @Test
    void findByUserIdAndIsCompleteFalseAndIsDeleteFalse_OnlyIncomplete_ReturnsPending() {
        Task completedTask = Task.builder()
                .taskText("Completed task")
                .userId(1L)
                .actionDate(DATE_NOW.plusDays(3))
                .isComplete(true) // помечена как выполненная
                .build();

        repository.save(task);          // incomplete
        repository.save(completedTask); // complete

        List<Task> pending = repository.findByUserIdAndIsCompleteFalseAndIsDeleteFalse(1L);

        assertEquals(1, pending.size());
        assertEquals("Test task 1", pending.get(0).getTaskText());
    }

    @Test
    void markAsDeleted_TaskExists_SetsIsDeleteTrue() {
        Task saved = repository.save(task);
        repository.markAsDeleted(saved.getTaskId());

        // findById должен вернуть empty, т.к. task помечен как удаленный
        assertTrue(repository.findByTaskIdAndIsDeleteFalse(saved.getTaskId()).isEmpty());
    }

    @Test
    void markAsDeleted_NonExistingTask_NoExceptionAndStateUnchanged() {
        // не должно кидать исключения при пометке несуществующего id
        repository.markAsDeleted(999L);
        // репозиторий по-прежнему пуст
        assertTrue(repository.findByIsDeleteFalse().isEmpty());
    }
}
