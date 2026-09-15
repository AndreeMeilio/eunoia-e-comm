package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "token_blacklisted")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenBlacklisted extends MetadataBaseEntity {
    @Column(
            nullable = false,
            columnDefinition = "text"
    )
    private String token;
    private LocalDateTime expirationDate;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
}
