package task.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import task.config.RabbitConfig;
import task.model.Task;
import task.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskSchedulerService {

    private final TaskRepository taskRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(cron = "${task.check-rate}") // task.check-rate - время проверки просроченных задач задается в application-postgres.properties
    @Async
    public void checkOverdueTasks() {
        log.info("Запуск проверки просроченных задач...");

        List<Task> tasks = taskRepository.findByIsDeleteFalse();
        LocalDateTime now = LocalDateTime.now();

        tasks.stream()
                .filter(task -> !task.getIsComplete()
                        && task.getActionDate() != null
                        && task.getActionDate().isBefore(now))
                .forEach(task -> {
                    log.warn(" Обнаружена просроченная задача #{}: {}", task.getTaskId(), task.getTaskText());
                    rabbitTemplate.convertAndSend(
                            RabbitConfig.TASK_EXCHANGE,
                            RabbitConfig.OVERDUE_TASK_ROUTING_KEY,
                            task
                    );
                });

        log.info("Проверка просроченных задач завершена");
    }
}
