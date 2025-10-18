package task.repository.jra;


import lombok.NonNull;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import task.model.User;
import task.repository.UserRepository;

import java.util.Optional;

@Profile({"h2", "postgres"})
@Repository
public interface UserRepositoryJra extends UserRepository, JpaRepository<User, Long> {
    public Optional<User> findByUserName(String userName);
}
