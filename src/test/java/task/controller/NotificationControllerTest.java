package task.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import task.model.Notification;
import task.service.NotificationService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class NotificationControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationController notificationController;

    private Notification notification;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(notificationController).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        notification = Notification.builder()
                .notificationId(1L)
                .text("New task available")
                .userId(1L)
                .taskId(2L)
                .isRead(false)
                .build();
    }

    @Test
    void getAllNotifications_WhenExist_ReturnsOkAndList() throws Exception {
        when(notificationService.getAllNotifications()).thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("New task available"));

        verify(notificationService).getAllNotifications();
    }

    @Test
    void getUserNotifications_ValidUserId_ReturnsOkAndList() throws Exception {
        when(notificationService.getUserNotifications(1L)).thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(1));

        verify(notificationService).getUserNotifications(1L);
    }

    @Test
    void getUserNotificationsUnread_UnreadExist_ReturnsOkAndUnreadList() throws Exception {
        when(notificationService.getUserNotificationsUnread(1L)).thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications/user/1/unread"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isRead").value(false));

        verify(notificationService).getUserNotificationsUnread(1L);
    }

    @Test
    void createNotification_ValidData_ReturnsCreated() throws Exception {
        when(notificationService.createNotification(any(Notification.class))).thenReturn(notification);

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notification)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.text").value("New task available"));

        verify(notificationService).createNotification(any(Notification.class));
    }
}
