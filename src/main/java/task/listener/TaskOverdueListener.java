package task.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import task.config.RabbitConfig;
import task.model.Notification;
import task.model.Task;
import task.service.NotificationService;

@Component
@RequiredArgsConstructor
@Slf4j
public class TaskOverdueListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitConfig.OVERDUE_TASK_QUEUE)
    public void handleOverdueTask(Task task) {
        log.warn("Получено событие просроченной задачи из RabbitMQ: #{}", task.getTaskId());

        Notification notification = Notification.builder()
                .text(" Задача просрочена: " + task.getTaskText())
                .taskId(task.getTaskId())
                .userId(task.getUserId())
                .build();

        notificationService.createNotification(notification);

        log.info("Уведомление о просроченной задаче #{} создано", task.getTaskId());
    }
}
