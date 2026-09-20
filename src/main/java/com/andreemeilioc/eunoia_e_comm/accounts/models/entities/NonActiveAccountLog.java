package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.NonActiveActionTypeEnum;
import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "non_active_account_log")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class NonActiveAccountLog extends MetadataBaseEntity {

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_by")
    private Account actionBy;
}
