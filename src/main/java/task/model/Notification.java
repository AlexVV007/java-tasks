package task.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
@Entity
@Table(name = "notifications")
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;

    @NonNull
    private String text;

    @NonNull
    @Builder.Default
    private LocalDateTime dateCreate = LocalDateTime.now();

    @NonNull
    private Long taskId;

    @NonNull
    private Long userId;

    @NonNull
    @Builder.Default
    private Boolean isRead = false;
}
