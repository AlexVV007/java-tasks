package task.repository.jra;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import task.model.Notification;
import task.model.Task;
import task.repository.NotificationRepository;
import task.repository.TaskRepository;

import java.util.List;
@Profile({"h2", "postgres"})
@Repository
public interface NotificationRepositoryJra extends NotificationRepository, JpaRepository<Notification, Long> {
    public List<Notification> findByUserId(Long userId);

    public List<Notification> findByUserIdAndIsReadFalse(Long userId);
}
