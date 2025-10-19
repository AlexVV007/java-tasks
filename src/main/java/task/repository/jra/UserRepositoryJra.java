package task.repository.jra;


import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import task.model.User;
import task.repository.UserRepository;

@Profile("h2")
@Repository
public interface UserRepositoryJra extends UserRepository, JpaRepository<User, Long> {
}
