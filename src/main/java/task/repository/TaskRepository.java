package task.repository;

import task.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    public List<Task> findByIsDeleteFalse();
    public List<Task> findByUserIdAndIsDeleteFalse(Long userId);
    public List<Task> findByUserIdAndIsCompleteFalseAndIsDeleteFalse(Long userId) ;
    public Task save(Task task) ;
    public Optional<Task> findByTaskIdAndIsDeleteFalse(Long taskId);
    public void markAsDeleted(Long taskId);

}
