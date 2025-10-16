package task.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import task.model.User;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryImplTest {

    private UserRepositoryImpl repository;
    private User user;

    @BeforeEach
    void setUp() {
        repository = new UserRepositoryImpl();

        user = User.builder()
                .login("login1")
                .password("pass123")
                .email("user1@mail.com")
                .userName("user1Name")
                .build();
    }

    @Test
    void save_NewUser_AssignsIdAndStoresUser() {
        // Act
        User saved = repository.save(user);

        // Assert
        assertNotNull(saved.getUserId(), "Id должен быть назначен");
        assertEquals(1, repository.findAll().size(), "В репозитории должен быть 1 пользователь");
    }

    @Test
    void findByUserName_UserExists_ReturnsUser() {
        // Arrange
        repository.save(user);

        // Act
        Optional<User> result = repository.findByUserName("user1Name");

        // Assert
        assertTrue(result.isPresent(), "Пользователь должен быть найден");
        assertEquals("login1", result.get().getLogin());
    }

    @Test
    void findByUserName_UserNotExists_ReturnsEmpty() {
        // Arrange
        repository.save(user);

        // Act
        Optional<User> result = repository.findByUserName("unknown");

        // Assert
        assertTrue(result.isEmpty(), "Ожидаем пустой Optional");
    }

    @Test
    void findById_ExistingId_ReturnsUser() {
        // Arrange
        User saved = repository.save(user);

        // Act
        Optional<User> found = repository.findById(saved.getUserId());

        // Assert
        assertTrue(found.isPresent(), "Пользователь должен быть найден");
        assertEquals(saved.getUserName(), found.get().getUserName());
    }

    @Test
    void findById_NonExistingId_ReturnsEmpty() {
        // Act
        Optional<User> found = repository.findById(999L);

        // Assert
        assertTrue(found.isEmpty(), "Ожидаем Optional.empty для несуществующего id");
    }

    @Test
    void findAll_WhenMultipleUsersExist_ReturnsAllUsers() {
        // Arrange
        repository.save(user);
        repository.save(User.builder()
                .login("login2")
                .password("pass456")
                .email("user2@mail.com")
                .userName("user2Name")
                .build());

        // Act
        List<User> all = repository.findAll();

        // Assert
        assertEquals(2, all.size(), "Ожидаем 2 пользователя");
    }

    @Test
    void save_UserWithExistingId_OverwritesExistingUser() {
        // Arrange
        User saved = repository.save(user);
        saved.setEmail("updated@mail.com");

        // Act
        repository.save(saved);

        // Assert
        Optional<User> found = repository.findById(saved.getUserId());
        assertTrue(found.isPresent());
        assertEquals("updated@mail.com", found.get().getEmail(), "Email должен быть обновлён");
    }
}
