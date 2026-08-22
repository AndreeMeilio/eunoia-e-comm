package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class AccountProfileWritingResponse extends AccountProfileBasicResponse{
    private AccountBasicResponse account;
}
