package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AccountProfileWritingResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String alias;
    private String phoneNumber;

    private AccountBasicResponse account;
}
