package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.NonActiveActionTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "non_active_account_log")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class NonActiveAccountLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)
    private NonActiveActionTypeEnum action;
    @Column(
            nullable = false
    )
    private LocalDateTime nonActiveTime;
    @Column(
            nullable = false
    )
    private String reason;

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

    public NonActiveAccountLog(NonActiveActionTypeEnum action, LocalDateTime nonActiveTime, String reason, Account account, Account actionBy) {
        this.action = action;
        this.nonActiveTime = nonActiveTime;
        this.reason = reason;
        this.account = account;
        this.actionBy = actionBy;
    }

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne
    @JoinColumn(name = "action_by")
    private Account actionBy;
}
