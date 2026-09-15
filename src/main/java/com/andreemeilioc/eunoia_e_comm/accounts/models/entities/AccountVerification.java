package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.AccountVerificationType;
import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "account_verification")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountVerification extends MetadataBaseEntity {
    @Column(
            nullable = false
    )
    private String code;
    private LocalDateTime requestedAt;
    private LocalDateTime verifiedAt;
    @Enumerated(EnumType.STRING)
    private AccountVerificationType type;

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
