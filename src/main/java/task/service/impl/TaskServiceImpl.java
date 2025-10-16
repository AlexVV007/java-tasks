package task.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import task.model.Notification;
import task.model.Task;
import task.repository.TaskRepository;
import task.service.TaskService;

@Service
@AllArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    public List<Task> getAllTasks() {
        return taskRepository.findAllIsDeleteFalse();
    }
    @Override
    public List<Task> getUserTasks(Long userId) {
        return taskRepository.findByUserIdAndIsDeleteFalse(userId);
    }
    @Override
    public List<Task> getUserTasksPending(Long userId) {
        return taskRepository.findByUserIdAndIsCompleteFalseAndIsDeleteFalse(userId);
    }
    @Override
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }
    @Override
    public void deleteTask(Long taskId) {
        taskRepository.markAsDeleted(taskId);
    }

}