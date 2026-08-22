package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AccountEssentialAuthResponse extends AccountBasicResponse{
    Set<RoleBasicResponse> roles;
}
