package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "token_blacklisted")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TokenBlacklisted {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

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
