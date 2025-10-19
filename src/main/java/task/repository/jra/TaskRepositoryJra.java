package task.repository.jra;

import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import task.model.Task;
import task.model.User;
import task.repository.TaskRepository;
import task.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Profile({"h2", "postgres"})
@Repository
public interface TaskRepositoryJra extends TaskRepository, JpaRepository<Task, Long> {


    public List<Task> findByIsDeleteFalse();

    public List<Task> findByUserIdAndIsDeleteFalse(Long userId);

    public List<Task> findByUserIdAndIsCompleteFalseAndIsDeleteFalse(Long userId) ;

    public Optional<Task> findByTaskIdAndIsDeleteFalse(Long taskId);
    @Transactional
    @Modifying
    @Query("UPDATE Task t SET t.isDelete = true WHERE t.taskId = ?1")
    public void markAsDeleted(Long taskId);

}