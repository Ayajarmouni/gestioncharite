package ma.emsi.gestioncharite.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Positive
    private BigDecimal amount;          // ← renommé en "amount" (BigDecimal) pour cohérence

    @Column(updatable = false)
    private LocalDateTime dateDon;

    private String methodePaiement;     // STRIPE ou PAYPAL

    private String transactionId;       // ID retourné par Stripe/PayPal

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "charity_action_id", nullable = false)
    private CharityAction charityAction;

    @PrePersist
    public void prePersist() {
        this.dateDon = LocalDateTime.now();
    }
}