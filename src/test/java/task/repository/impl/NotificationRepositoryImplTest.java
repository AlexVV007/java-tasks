package task.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import task.model.Notification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationRepositoryImplTest {

    private NotificationRepositoryImpl repository;
    private Notification notification;

    @BeforeEach
    void setUp() {
        repository = new NotificationRepositoryImpl();

        notification = Notification.builder()
                .text("Reminder about task")
                .taskId(1L)
                .userId(10L)
                .isRead(false)
                .build();
    }

    @Test
    void save_NewNotification_AssignsIdAndStoresNotification() {
        // Act
        Notification saved = repository.save(notification);

        // Assert
        assertNotNull(saved.getNotificationId(), "Id должен быть присвоен");
        assertEquals(1, repository.findAll().size(), "Ожидаем 1 уведомление в репозитории");
    }

    @Test
    void findByUserId_UserHasNotifications_ReturnsCorrectList() {
        // Arrange
        repository.save(notification);
        repository.save(Notification.builder()
                .text("Another one")
                .taskId(2L)
                .userId(20L)
                .isRead(false)
                .build());

        // Act
        List<Notification> list = repository.findByUserId(10L);

        // Assert
        assertEquals(1, list.size(), "Ожидаем 1 уведомление для userId=10");
        assertEquals("Reminder about task", list.get(0).getText());
    }

    @Test
    void findByUserId_UserHasNoNotifications_ReturnsEmptyList() {
        // Arrange
        repository.save(notification);

        // Act
        List<Notification> list = repository.findByUserId(999L);

        // Assert
        assertTrue(list.isEmpty(), "Список должен быть пуст для неизвестного пользователя");
    }

    @Test
    void findByUserIdAndIsReadFalse_HasUnread_ReturnsOnlyUnread() {
        // Arrange
        repository.save(notification); // unread
        repository.save(Notification.builder()
                .text("Read message")
                .taskId(2L)
                .userId(10L)
                .isRead(true)
                .build());

        // Act
        List<Notification> unread = repository.findByUserIdAndIsReadFalse(10L);

        // Assert
        assertEquals(1, unread.size(), "Ожидаем только одно непрочитанное уведомление");
        assertFalse(unread.get(0).getIsRead(), "Уведомление должно быть непрочитанным");
    }

    @Test
    void findByUserIdAndIsReadFalse_NoUnread_ReturnsEmptyList() {
        // Arrange
        repository.save(Notification.builder()
                .text("Read message")
                .taskId(3L)
                .userId(15L)
                .isRead(true)
                .build());

        // Act
        List<Notification> unread = repository.findByUserIdAndIsReadFalse(15L);

        // Assert
        assertTrue(unread.isEmpty(), "Ожидаем пустой список при отсутствии непрочитанных");
    }

    @Test
    void save_ExistingNotificationId_UpdatesStoredNotification() {
        // Arrange
        Notification saved = repository.save(notification);
        saved.setText("Updated text");

        // Act
        repository.save(saved);

        // Assert
        List<Notification> all = repository.findAll();
        assertEquals(1, all.size());
        assertEquals("Updated text", all.get(0).getText(), "Текст должен быть обновлён");
    }

    @Test
    void findAll_MultipleNotifications_ReturnsAll() {
        // Arrange
        repository.save(notification);
        repository.save(Notification.builder()
                .text("Second note")
                .taskId(2L)
                .userId(10L)
                .isRead(false)
                .build());

        // Act
        List<Notification> all = repository.findAll();

        // Assert
        assertEquals(2, all.size(), "Ожидаем 2 уведомления");
    }
}
