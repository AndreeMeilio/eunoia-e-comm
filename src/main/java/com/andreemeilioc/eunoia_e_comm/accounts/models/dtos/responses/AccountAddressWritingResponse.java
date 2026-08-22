package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class AccountAddressWritingResponse extends AccountAddressBasicResponse{
    private AccountBasicResponse account;
}
