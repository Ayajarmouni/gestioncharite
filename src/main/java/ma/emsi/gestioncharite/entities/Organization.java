package ma.emsi.gestioncharite.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "organizations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nom;

    @NotBlank
    private String adresseLegale;

    @NotBlank
    @Column(unique = true)
    private String numFiscal;

    @NotBlank
    private String contactPrincipal;

    private String description;

    private String logoUrl;

    @Enumerated(EnumType.STRING)
    private StatutOrganization statut;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "admin_id")
    private User admin;

    @OneToMany(mappedBy = "organization", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<CharityAction> actions;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.statut == null) this.statut = StatutOrganization.PENDING;
    }

    public enum StatutOrganization {
        PENDING,
        APPROVED,
        REJECTED
    }
}
