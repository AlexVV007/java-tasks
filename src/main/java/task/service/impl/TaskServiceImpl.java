package task.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import task.config.RabbitConfig;
import task.model.Notification;
import task.model.Task;
import task.repository.TaskRepository;
import task.service.TaskService;

@Service
@AllArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final RabbitTemplate rabbitTemplate;
    @Override
    @Cacheable(value = "tasks", key = "'all'")
    public List<Task> getAllTasks() {
        return taskRepository.findByIsDeleteFalse();
    }
    @Override
    @Cacheable(value = "tasks", key = "'user:' + #userId")
        public List<Task> getUserTasks(Long userId) {
        return taskRepository.findByUserIdAndIsDeleteFalse(userId);
    }
    @Override
    @Cacheable(value = "tasks", key = "'pending user:' + #userId")
    public List<Task> getUserTasksPending(Long userId) {
        return taskRepository.findByUserIdAndIsCompleteFalseAndIsDeleteFalse(userId);
    }
    @Override
    @Caching(evict = {
            @CacheEvict(value = "tasks", key = "'all'"),
            @CacheEvict(value = "tasks", key = "'user:' + #task.userId"),
            @CacheEvict(value = "tasks", key = "'pending user:' + #task.userId")
    })
    public Task createTask(Task task) {
        Task saved = taskRepository.save(task);

        // Публикуем событие в RabbitMQ
        rabbitTemplate.convertAndSend(
                RabbitConfig.TASK_EXCHANGE,
                RabbitConfig.TASK_ROUTING_KEY,
                saved
        );

        return saved;
    }
    @Override
    @Caching(evict = {
            @CacheEvict(value = "tasks", key = "'all'"),
            @CacheEvict(value = "tasks", key = "'user:' + #task.userId"),
            @CacheEvict(value = "tasks", key = "'pending user:' + #task.userId")
    })
    public void deleteTask(Long taskId) {
        taskRepository.markAsDeleted(taskId);
    }

}