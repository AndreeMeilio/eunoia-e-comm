package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.AccountVerificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "account_verification")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AccountVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;
    @Column(
            nullable = false
    )
    private String code;
    private LocalDateTime requestedAt;
    private LocalDateTime verifiedAt;
    @Enumerated(EnumType.STRING)
    private AccountVerificationType type;
    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    public AccountVerification(
            String code,
            LocalDateTime requestedAt,
            LocalDateTime verifiedAt,
            Account account,
            AccountVerificationType type
    ) {
        this.code = code;
        this.requestedAt = requestedAt;
        this.verifiedAt = verifiedAt;
        this.account = account;
        this.type = type;
    }

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
}
