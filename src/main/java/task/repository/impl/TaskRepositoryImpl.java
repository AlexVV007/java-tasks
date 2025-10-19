package task.repository.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import task.model.Task;
import task.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class TaskRepositoryImpl implements TaskRepository {
    private final ConcurrentHashMap<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    @Override
    public List<Task> findAllIsDeleteFalse() {
        return tasks.values().stream()
                .filter(task -> !task.getIsDelete())
                .collect(Collectors.toList());
    }
    @Override
    public List<Task> findByUserIdAndIsDeleteFalse(Long userId) {
        return tasks.values().stream()
                .filter(task -> task.getUserId().equals(userId) && !task.getIsDelete())
                .collect(Collectors.toList());
    }
    @Override
    public List<Task> findByUserIdAndIsCompleteFalseAndIsDeleteFalse(Long userId) {
        return tasks.values().stream()
                .filter(task -> task.getUserId().equals(userId)
                        && !task.getIsComplete()
                        && !task.getIsDelete())
                .collect(Collectors.toList());
    }
    @Override
    public Task save(Task task) {
        if (task.getTaskId() == null) {
            task.setTaskId(idCounter.getAndIncrement());
            task.setCreateDate(LocalDateTime.now());
        }
        tasks.put(task.getTaskId(), task);
        return task;
    }
    @Override
    public Optional<Task> findByIdAndIsDeleteFalse(Long taskId) {
        Task task = tasks.get(taskId);
        return (task != null && !task.getIsDelete()) ? Optional.of(task) : Optional.empty();
    }
    @Override
    public void markAsDeleted(Long taskId) {
        Optional.ofNullable(tasks.get(taskId))
                .ifPresent(task -> task.setIsDelete(true));
    }
}
