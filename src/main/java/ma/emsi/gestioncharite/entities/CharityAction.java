package ma.emsi.gestioncharite.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "charity_actions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CharityAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String title;               // ← unifié en "title" (anglais) pour cohérence avec le reste du code

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDate dateAction;

    private String lieu;

    @Positive
    private BigDecimal objectifCollecte; // ← BigDecimal plus précis pour les montants

    private BigDecimal montantActuel = BigDecimal.ZERO;

    private String mediaUrl;

    @Enumerated(EnumType.STRING)
    private StatutAction statut;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "charityAction", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Donation> donations;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.statut == null) this.statut = StatutAction.ACTIVE;
        if (this.montantActuel == null) this.montantActuel = BigDecimal.ZERO;
    }

    public enum StatutAction {
        ACTIVE,
        ARCHIVEE,
        TERMINEE
    }
}
