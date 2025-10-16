package task.repository;

import task.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    public List<Task> findAllIsDeleteFalse();
    public List<Task> findByUserIdAndIsDeleteFalse(Long userId);
    public List<Task> findByUserIdAndIsCompleteFalseAndIsDeleteFalse(Long userId) ;
    public Task save(Task task) ;
    public Optional<Task> findByIdAndIsDeleteFalse(Long taskId);
    public void markAsDeleted(Long taskId);

}
