package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountProfileBasicReadingResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String alias;
    private String phoneNumber;
}
