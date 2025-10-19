package task.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import task.model.Notification;
import task.repository.NotificationRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private Notification notification;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        notification = Notification.builder()
                .notificationId(1L)
                .text("Task reminder")
                .taskId(1L)
                .userId(10L)
                .isRead(false)
                .build();
    }

    @Test
    void getAllNotifications_WhenExist_ReturnsList() {
        when(notificationRepository.findAll()).thenReturn(List.of(notification));

        List<Notification> result = notificationService.getAllNotifications();

        assertEquals(1, result.size());
        assertEquals("Task reminder", result.get(0).getText());
        verify(notificationRepository).findAll();
    }

    @Test
    void getUserNotifications_ValidUserId_ReturnsNotifications() {
        when(notificationRepository.findByUserId(10L)).thenReturn(List.of(notification));

        List<Notification> result = notificationService.getUserNotifications(10L);

        assertEquals(1, result.size());
        verify(notificationRepository).findByUserId(10L);
    }

    @Test
    void getUserNotifications_NoNotifications_ReturnsEmptyList() {
        when(notificationRepository.findByUserId(99L)).thenReturn(List.of());

        List<Notification> result = notificationService.getUserNotifications(99L);

        assertTrue(result.isEmpty());
        verify(notificationRepository).findByUserId(99L);
    }

    @Test
    void getUserNotificationsUnread_HasUnread_ReturnsOnlyUnread() {
        when(notificationRepository.findByUserIdAndIsReadFalse(10L)).thenReturn(List.of(notification));

        List<Notification> unread = notificationService.getUserNotificationsUnread(10L);

        assertEquals(1, unread.size());
        assertFalse(unread.get(0).getIsRead());
        verify(notificationRepository).findByUserIdAndIsReadFalse(10L);
    }

    @Test
    void createNotification_ValidNotification_SavesAndReturns() {
        when(notificationRepository.save(notification)).thenReturn(notification);

        Notification created = notificationService.createNotification(notification);

        assertNotNull(created);
        assertEquals("Task reminder", created.getText());
        verify(notificationRepository).save(notification);
    }
}
