package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.NonActiveActionTypeEnum;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class NonActiveAccountBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private LocalDateTime nonActiveTime;
    private NonActiveActionTypeEnum action;
    private String reason;
    private AccountBasicResponse account;
    private AccountBasicResponse actionBy;
}
