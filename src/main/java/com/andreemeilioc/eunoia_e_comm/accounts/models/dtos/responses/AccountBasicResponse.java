package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import lombok.*;

@Getter @Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String username;
    private String email;
    private Boolean isDisabled;
    private Boolean isBlacklisted;
}
