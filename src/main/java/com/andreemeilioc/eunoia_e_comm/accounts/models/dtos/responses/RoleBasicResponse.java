package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RoleBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String roleName;
}
