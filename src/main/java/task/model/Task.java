package task.model;

import jakarta.persistence.*;
import lombok.*;


import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long taskId;

    @NonNull
    @Builder.Default
    private String taskText = "New task";

    private LocalDateTime actionDate;

    @NonNull
    @Builder.Default
    private LocalDateTime createDate = LocalDateTime.now();

    @NonNull
    @Builder.Default
    private Boolean isComplete = false;

    @NonNull
    private Long userId;

    @NonNull
    @Builder.Default
    private Boolean isDelete = false;

}