package task.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import task.config.RabbitConfig;
import task.model.Notification;
import task.model.Task;
import task.service.NotificationService;

@Component
@RequiredArgsConstructor
public class TaskCreatedListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitConfig.TASK_QUEUE)
    public void handleTaskCreated(Task task) {
        Notification notification = Notification.builder()
                .text("Создана новая задача: " + task.getTaskText())
                .taskId(task.getTaskId())
                .userId(task.getUserId())
                .build();
        notificationService.createNotification(notification);
        System.out.println(" Получено сообщение от RabbitMQ: создана задача #" + task.getTaskId());
    }
}