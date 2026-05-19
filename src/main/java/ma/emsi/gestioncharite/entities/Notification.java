package ma.emsi.gestioncharite.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    private LocalDateTime sentDate;

    private boolean read = false;

    @Enumerated(EnumType.STRING)
    private NotificationType type;
}