package task.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import task.model.User;
import task.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = User.builder()
                .userId(1L)
                .login("userLogin")
                .password("12345")
                .userName("userName")
                .email("user@mail.com")
                .build();
    }

    @Test
    void getAllUsers_WhenUsersExist_ReturnsUserList() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<User> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("userName", result.get(0).getUserName());
        verify(userRepository).findAll();
    }

    @Test
    void register_ValidUser_SavesUser() {
        when(userRepository.save(any(User.class))).thenReturn(user);

        User saved = userService.register(user);

        assertNotNull(saved);
        assertEquals("userLogin", saved.getLogin());
        verify(userRepository).save(user);
    }

    @Test
    void login_ValidCredentials_ReturnsUser() {
        when(userRepository.findByUserName("userName")).thenReturn(Optional.of(user));

        Optional<User> result = userService.login("userName", "12345");

        assertTrue(result.isPresent());
        assertEquals("userLogin", result.get().getLogin());
        verify(userRepository).findByUserName("userName");
    }

    @Test
    void login_InvalidPassword_ReturnsEmpty() {
        when(userRepository.findByUserName("userName")).thenReturn(Optional.of(user));

        Optional<User> result = userService.login("userName", "wrongPass");

        assertTrue(result.isEmpty());
        verify(userRepository).findByUserName("userName");
    }

    @Test
    void getUserById_ExistingId_ReturnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserById(1L);

        assertTrue(result.isPresent());
        assertEquals("userLogin", result.get().getLogin());
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_NonExistingId_ReturnsEmpty() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<User> result = userService.getUserById(99L);

        assertTrue(result.isEmpty());
    }
}
